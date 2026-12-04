package com.mywifi.ly;

import java.io.BufferedReader;
import java.io.FileReader;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * يكتشف الأجهزة المتصلة بنقطة الاتصال بدون أي صلاحيات نظام:
 *  - يحدد واجهة نقطة الاتصال (ap0 / swlan0 / wlan1 ...) وشبكتها الفرعية
 *  - يفحص كل العناوين (ICMP/TCP) لمعرفة المتصل منها
 *  - يقرأ جدول ARP للحصول على MAC (إن سمح به النظام)
 *  - يحاول معرفة اسم الجهاز (mDNS / NetBIOS)
 */
final class NetworkScanner {

    interface Listener {
        /** يُستدعى من خيط الخلفية. discoveryAvailable=false إذا تعذّر تحديد واجهة النقطة. */
        void onResult(List<ConnectedDevice> devices, boolean discoveryAvailable);
    }

    private static final int INTERVAL_MS = 7000;
    private static final int MAX_MISSED = 3;   // عدد الفحوص الفائتة قبل اعتبار الجهاز غادر
    private static final int MAX_NAME_TRIES = 3;

    private final Listener listener;
    private Session session;

    NetworkScanner(Listener listener) {
        this.listener = listener;
    }

    synchronized void start() {
        if (session != null) return;
        session = new Session();
        session.start();
    }

    synchronized void stop() {
        if (session != null) {
            session.cancel();
            session = null;
        }
    }

    synchronized void scanNow() {
        if (session != null) session.triggerNow();
    }

    // ------------------------------------------------------------------

    private static final class Entry {
        final String ip;
        String mac;
        String name;
        int missed;
        int nameTries;

        Entry(String ip) {
            this.ip = ip;
        }
    }

    private static final class Subnet {
        final String prefix;   // مثال: "192.168.43."
        final String selfIp;
        final String iface;

        Subnet(String prefix, String selfIp, String iface) {
            this.prefix = prefix;
            this.selfIp = selfIp;
            this.iface = iface;
        }

        boolean contains(String ip) {
            return ip.startsWith(prefix);
        }
    }

    private final class Session {
        private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        private final Map<String, Entry> entries = new LinkedHashMap<>();
        private final AtomicBoolean busy = new AtomicBoolean(false);
        private volatile boolean cancelled = false;

        void start() {
            scheduler.scheduleWithFixedDelay(new Runnable() {
                @Override
                public void run() {
                    scan();
                }
            }, 1200, INTERVAL_MS, TimeUnit.MILLISECONDS);
        }

        void triggerNow() {
            if (cancelled || busy.get()) return;
            try {
                scheduler.execute(new Runnable() {
                    @Override
                    public void run() {
                        scan();
                    }
                });
            } catch (RuntimeException ignored) {
            }
        }

        void cancel() {
            cancelled = true;
            scheduler.shutdownNow();
        }

        private void scan() {
            if (cancelled || !busy.compareAndSet(false, true)) return;
            try {
                List<Subnet> subnets = findSubnets();
                Set<String> alive = new LinkedHashSet<>();
                Map<String, String> macs = new HashMap<>();

                for (Subnet s : subnets) {
                    alive.addAll(sweep(s));
                    if (cancelled) return;
                }
                readArp(subnets, alive, macs);
                if (cancelled) return;

                for (String ip : alive) {
                    Entry e = entries.get(ip);
                    if (e == null) {
                        e = new Entry(ip);
                        entries.put(ip, e);
                    }
                    e.missed = 0;
                    String mac = macs.get(ip);
                    if (mac != null) e.mac = mac;
                }
                Iterator<Map.Entry<String, Entry>> it = entries.entrySet().iterator();
                while (it.hasNext()) {
                    Entry e = it.next().getValue();
                    if (!alive.contains(e.ip)) {
                        e.missed++;
                        if (e.missed >= MAX_MISSED) it.remove();
                    }
                }

                resolveNames();
                if (cancelled) return;

                List<ConnectedDevice> out = new ArrayList<>();
                for (Entry e : entries.values()) {
                    if (e.missed < MAX_MISSED) out.add(new ConnectedDevice(e.ip, e.mac, e.name));
                }
                Collections.sort(out, new Comparator<ConnectedDevice>() {
                    @Override
                    public int compare(ConnectedDevice a, ConnectedDevice b) {
                        return lastOctetInt(a) - lastOctetInt(b);
                    }
                });
                listener.onResult(out, !subnets.isEmpty());
            } catch (Throwable ignored) {
                // لا نريد أن يتوقف المسح بسبب خطأ عابر
            } finally {
                busy.set(false);
            }
        }

        private int lastOctetInt(ConnectedDevice d) {
            try {
                return Integer.parseInt(d.lastOctet());
            } catch (NumberFormatException e) {
                return 0;
            }
        }

        // --------------------------------------------------- الواجهات

        private List<Subnet> findSubnets() {
            List<Subnet> out = new ArrayList<>();
            Set<String> seen = new LinkedHashSet<>();
            try {
                Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces();
                if (en == null) return out;
                while (en.hasMoreElements()) {
                    NetworkInterface ni = en.nextElement();
                    try {
                        if (!ni.isUp() || ni.isLoopback()) continue;
                    } catch (SocketException e) {
                        continue;
                    }
                    String name = ni.getName() == null ? "" : ni.getName().toLowerCase(Locale.US);
                    if (name.startsWith("p2p") || name.startsWith("rmnet") || name.startsWith("ccmni")
                            || name.startsWith("tun") || name.startsWith("dummy") || name.startsWith("lo")) {
                        continue;
                    }
                    for (InterfaceAddress ia : ni.getInterfaceAddresses()) {
                        InetAddress a = ia.getAddress();
                        if (!(a instanceof Inet4Address) || a.isLoopbackAddress() || a.isLinkLocalAddress()) {
                            continue;
                        }
                        byte[] b = a.getAddress();
                        int last = b[3] & 0xFF;
                        boolean apName = name.startsWith("ap") || name.startsWith("softap")
                                || name.startsWith("swlan") || name.startsWith("wigig")
                                || name.matches("wlan[1-9]\\d*");
                        boolean wlanGateway = name.startsWith("wlan") && last == 1;
                        if (!apName && !wlanGateway) continue;
                        String prefix = (b[0] & 0xFF) + "." + (b[1] & 0xFF) + "." + (b[2] & 0xFF) + ".";
                        if (seen.add(prefix)) {
                            out.add(new Subnet(prefix, a.getHostAddress(), name));
                        }
                    }
                }
            } catch (Exception ignored) {
            }
            return out;
        }

        // --------------------------------------------------- فحص العناوين

        private Set<String> sweep(final Subnet s) {
            Set<String> found = new LinkedHashSet<>();
            ExecutorService pool = Executors.newFixedThreadPool(48);
            try {
                List<Callable<String>> tasks = new ArrayList<>();
                for (int i = 1; i <= 254; i++) {
                    final String ip = s.prefix + i;
                    if (ip.equals(s.selfIp)) continue;
                    tasks.add(new Callable<String>() {
                        @Override
                        public String call() {
                            try {
                                if (cancelled) return null;
                                return InetAddress.getByName(ip).isReachable(300) ? ip : null;
                            } catch (Exception e) {
                                return null;
                            }
                        }
                    });
                }
                List<Future<String>> results = pool.invokeAll(tasks, 15, TimeUnit.SECONDS);
                for (Future<String> f : results) {
                    try {
                        if (f.isDone() && !f.isCancelled()) {
                            String ip = f.get();
                            if (ip != null) found.add(ip);
                        }
                    } catch (Exception ignored) {
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                pool.shutdownNow();
            }
            return found;
        }

        // --------------------------------------------------- جدول ARP

        private void readArp(List<Subnet> subnets, Set<String> alive, Map<String, String> macs) {
            if (subnets.isEmpty()) return;
            BufferedReader r = null;
            try {
                r = new BufferedReader(new FileReader("/proc/net/arp"));
                r.readLine(); // العنوان
                String line;
                while ((line = r.readLine()) != null) {
                    String[] p = line.trim().split("\\s+");
                    if (p.length < 4) continue;
                    String ip = p[0];
                    String flags = p[2];
                    String mac = p[3];
                    if ("0x0".equals(flags) || "00:00:00:00:00:00".equals(mac)) continue;
                    for (Subnet s : subnets) {
                        if (s.contains(ip) && !ip.equals(s.selfIp)) {
                            alive.add(ip);
                            macs.put(ip, mac.toUpperCase(Locale.US));
                        }
                    }
                }
            } catch (Exception ignored) {
                // أندرويد 10+ يمنع قراءة /proc/net — نكتفي بنتائج الفحص
            } finally {
                if (r != null) {
                    try {
                        r.close();
                    } catch (Exception ignored) {
                    }
                }
            }
        }

        // --------------------------------------------------- الأسماء

        private void resolveNames() {
            List<NameTask> tasks = new ArrayList<>();
            for (final Entry e : entries.values()) {
                if (e.name == null && e.missed == 0 && e.nameTries < MAX_NAME_TRIES) {
                    e.nameTries++;
                    tasks.add(new NameTask(e));
                }
            }
            if (tasks.isEmpty()) return;
            ExecutorService pool = Executors.newFixedThreadPool(Math.min(8, tasks.size()));
            try {
                pool.invokeAll(tasks, 4, TimeUnit.SECONDS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            } finally {
                pool.shutdownNow();
            }
        }
    }

    /** مهمة حل اسم لجهاز واحد. */
    private static final class NameTask implements Callable<Void> {
        private final Entry entry;

        NameTask(Entry entry) {
            this.entry = entry;
        }

        @Override
        public Void call() {
            String n = NameResolver.resolve(entry.ip);
            if (n != null) entry.name = n;
            return null;
        }
    }
}
