import { useEffect, useState } from "react";
import { QRCodeSVG } from "qrcode.react";
import {
  Check,
  Copy,
  Eye,
  EyeOff,
  Info,
  Lock,
  Minus,
  Pencil,
  Plus,
  Power,
  RefreshCw,
  Smartphone,
  Trash2,
  TriangleAlert,
  Users,
  Wifi,
} from "lucide-react";
import { cn } from "@/utils/cn";
import appIcon from "@/assets/app-icon.png";

/* ----------------------------------------------------------------------------
 * نموذج تفاعلي يحاكي تطبيق mywifi (نفس التصميم والسلوك المنطقي للتطبيق الحقيقي)
 * -------------------------------------------------------------------------- */

const PHONE_ID = "a1b2c3d4e5f60718";
const MODEL = "Samsung Galaxy A54";

type HS = "off" | "starting" | "on";
interface Dev {
  id: string;
  name: string | null;
  ip: string;
  alias?: string;
}

const POOL: Omit<Dev, "id">[] = [
  { name: "Alis iPhone", ip: "192.168.43.23" },
  { name: null, ip: "192.168.43.37" },
  { name: "DESKTOP-LAPTOP", ip: "192.168.43.52" },
  { name: null, ip: "192.168.43.64" },
];
const JOIN_DELAYS = [3200, 6200, 9200, 12200];

function rand(chars: string, n: number) {
  let s = "";
  for (let i = 0; i < n; i++) s += chars[Math.floor(Math.random() * chars.length)];
  return s;
}
function makeCreds() {
  return {
    ssid: "AndroidShare_" + Math.floor(1000 + Math.random() * 9000),
    pass: rand("abcdefghjkmnpqrstuvwxyzABCDEFGHJKMNPQRSTUVWXYZ23456789", 10),
  };
}
const last = (ip: string) => ip.split(".").pop();
const devName = (d: Dev) => d.alias ?? d.name ?? `جهاز #${last(d.ip)}`;

/* ------------------------------------------------------------------ مكونات صغيرة */

function Card({ className, children }: { className?: string; children: React.ReactNode }) {
  return (
    <div className={cn("rounded-[18px] border border-white/10 bg-white/[0.06] p-3", className)}>
      {children}
    </div>
  );
}

function IconBtn({
  children,
  onClick,
  tone = "default",
  label,
}: {
  children: React.ReactNode;
  onClick?: () => void;
  tone?: "default" | "danger";
  label: string;
}) {
  return (
    <button
      type="button"
      aria-label={label}
      onClick={onClick}
      className={cn(
        "grid h-7 w-7 shrink-0 place-items-center rounded-full bg-white/5 transition active:scale-90 hover:bg-white/10",
        tone === "danger" ? "text-red-400" : "text-slate-300",
      )}
    >
      {children}
    </button>
  );
}

function Pulse({ active, color, sweep }: { active: boolean; color: string; sweep?: boolean }) {
  return (
    <div className="pointer-events-none absolute inset-0">
      {[0, 1, 2].map((i) => (
        <span
          key={i}
          className={cn("absolute inset-0 rounded-full border", active && "animate-ring")}
          style={{
            borderColor: color,
            opacity: active ? undefined : 0.15,
            animationDelay: `${i * 0.85}s`,
            transform: active ? undefined : `scale(${0.5 + i * 0.22})`,
          }}
        />
      ))}
      {sweep && (
        <span
          className="absolute inset-2 animate-sweep rounded-full"
          style={{ background: `conic-gradient(from 0deg, transparent 0 70%, ${color}88 100%)` }}
        />
      )}
    </div>
  );
}

/* ------------------------------------------------------------------ شاشة التعرف */

function ScanStage({ onDone }: { onDone: () => void }) {
  const rows = [
    { label: "الجهاز", value: MODEL, s: "ok" },
    { label: "إصدار أندرويد", value: "أندرويد 14 (API 34)", s: "ok" },
    { label: "رقم ID للهاتف", value: PHONE_ID, s: "ok", mono: true },
    { label: "شبكة الواي فاي", value: "مدعومة", s: "ok" },
    { label: "خدمة الموقع", value: "مفعّلة", s: "ok" },
    { label: "الصلاحيات", value: "تُطلب عند التشغيل", s: "warn" },
  ];
  const [step, setStep] = useState(0);
  const done = step > rows.length;

  useEffect(() => {
    if (done) return;
    const t = setTimeout(() => setStep((s) => s + 1), step === 0 ? 700 : 420);
    return () => clearTimeout(t);
  }, [step, done]);

  return (
    <div className="flex min-h-full flex-col items-center px-4 pb-6 pt-3 animate-rise">
      <div className="relative mt-1 h-[150px] w-[150px]">
        <Pulse active color="#22d3ee" sweep={!done} />
        <div className="absolute left-1/2 top-1/2 grid h-[58px] w-[58px] -translate-x-1/2 -translate-y-1/2 place-items-center rounded-full bg-gradient-to-br from-cyan-400 to-violet-500 shadow-lg shadow-cyan-500/30">
          <Wifi className="h-7 w-7 text-white" />
        </div>
      </div>
      <h3 className="mt-2 text-[22px] font-extrabold tracking-wide">mywifi</h3>
      <p className="text-[10px] text-slate-400">شارك واي فاي هاتفك بلمسة واحدة</p>
      <p className={cn("mt-3 text-[13px] font-bold", done ? "text-emerald-400" : "text-cyan-300")}>
        {done ? "تم التعرف على هاتفك" : "جارٍ التعرف على هاتفك…"}
      </p>
      <p className="mb-3 h-4 text-[10px] text-slate-400">{done ? "هاتفك يدعم تشغيل نقطة اتصال واي فاي." : ""}</p>

      <Card className="w-full !p-0 px-3">
        {rows.map((r, i) => {
          const shown = step > i;
          return (
            <div
              key={r.label}
              className={cn(
                "flex items-center gap-2 py-[9px] transition-opacity duration-300",
                i < rows.length - 1 && "border-b border-white/[0.07]",
                shown ? "opacity-100" : "opacity-35",
              )}
            >
              <span
                className={cn(
                  "grid h-[20px] w-[20px] shrink-0 place-items-center rounded-full",
                  !shown ? "bg-white/10" : r.s === "ok" ? "bg-emerald-400/20 text-emerald-400" : "bg-amber-400/20 text-amber-400",
                )}
              >
                {shown && (r.s === "ok" ? <Check className="animate-pop h-3 w-3" /> : <Info className="animate-pop h-3 w-3" />)}
              </span>
              <span className="text-[11px] text-slate-400">{r.label}</span>
              <span
                dir={r.mono ? "ltr" : "auto"}
                className={cn("ms-auto truncate text-[11px] font-bold", r.mono && "font-mono")}
              >
                {shown ? r.value : "…"}
              </span>
            </div>
          );
        })}
      </Card>

      <button
        type="button"
        onClick={onDone}
        disabled={!done}
        className={cn(
          "mt-4 w-full rounded-2xl bg-gradient-to-br from-cyan-400 to-violet-500 py-3 text-[13px] font-bold text-white shadow-lg shadow-violet-500/20 transition duration-500 active:scale-[0.97]",
          done ? "translate-y-0 opacity-100" : "pointer-events-none translate-y-3 opacity-0",
        )}
      >
        عرض خيار نقطة الاتصال
      </button>
    </div>
  );
}

/* ------------------------------------------------------------------ الشاشة الرئيسية */

type Modal =
  | { kind: "qr" }
  | { kind: "remove"; dev: Dev }
  | { kind: "fix" }
  | { kind: "rename"; dev: Dev; value: string }
  | null;

function HomeStage() {
  const [hs, setHs] = useState<HS>("off");
  const [epoch, setEpoch] = useState(0);
  const [creds, setCreds] = useState(makeCreds);
  const [showPass, setShowPass] = useState(false);
  const [devices, setDevices] = useState<Dev[]>([]);
  const [limit, setLimit] = useState(5);
  const [auto, setAuto] = useState(false);
  const [modal, setModal] = useState<Modal>(null);
  const [toast, setToast] = useState<string | null>(null);

  const full = devices.length >= limit;
  const over = devices.length > limit;
  const on = hs === "on";

  const flash = (msg: string) => {
    setToast(msg);
    setTimeout(() => setToast((t) => (t === msg ? null : t)), 1900);
  };

  // تشغيل (جارٍ التشغيل → يعمل)
  useEffect(() => {
    if (hs !== "starting") return;
    const t = setTimeout(() => {
      setCreds(makeCreds());
      setHs("on");
    }, 1400);
    return () => clearTimeout(t);
  }, [hs]);

  // أجهزة تنضم (تحاكي مسح الباركود من أجهزة أخرى)
  useEffect(() => {
    if (hs !== "on") return;
    const plan = epoch <= 1 ? POOL : POOL.slice(0, 2);
    const timers = plan.map((d, i) =>
      setTimeout(
        () => setDevices((prev) => [...prev, { ...d, id: `${epoch}-${i}` }]),
        epoch <= 1 ? JOIN_DELAYS[i] : 2600 + i * 2200,
      ),
    );
    return () => timers.forEach(clearTimeout);
  }, [hs, epoch]);

  const restart = (msg = "أُعيد التشغيل بكلمة سر جديدة") => {
    setDevices([]);
    setShowPass(false);
    setEpoch((e) => e + 1);
    setHs("starting");
    flash(msg);
  };

  // فرض الحد تلقائياً
  useEffect(() => {
    if (on && auto && over) restart();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [on, auto, over]);

  const power = () => {
    if (hs === "off") {
      setEpoch((e) => e + 1);
      setHs("starting");
    } else {
      setHs("off");
      setDevices([]);
      setShowPass(false);
    }
  };

  const copy = (text: string) => {
    navigator.clipboard?.writeText(text).catch(() => undefined);
    flash("تم النسخ");
  };

  const chip =
    hs === "on"
      ? { t: "تعمل", c: "text-emerald-400 bg-emerald-400/15" }
      : hs === "starting"
        ? { t: "جارٍ التشغيل", c: "text-amber-400 bg-amber-400/15" }
        : { t: "متوقفة", c: "text-slate-400 bg-white/10" };

  const payload = `WIFI:T:WPA;S:${creds.ssid};P:${creds.pass};;`;
  const countColor = over ? "text-red-400 bg-red-400/15" : full ? "text-amber-400 bg-amber-400/15" : "text-emerald-400 bg-emerald-400/15";

  return (
    <div className="relative min-h-full animate-rise px-3.5 pb-6 pt-2">
      {/* طبقة النوافذ والتنبيهات: ملتصقة بالجزء المرئي من شاشة الهاتف حتى أثناء التمرير */}
      <div className="sticky top-0 z-30 -mx-3.5 -mt-2 h-0">
        <div className="pointer-events-none absolute inset-x-0 top-0 h-[608px] overflow-hidden">
      {/* النوافذ */}
      {modal && (
        <div
          className="pointer-events-auto absolute inset-0 flex items-center justify-center bg-black/70 p-5 backdrop-blur-[2px]"
          onClick={() => setModal(null)}
        >
          <div
            onClick={(e) => e.stopPropagation()}
            className="w-full animate-pop rounded-[24px] border border-white/15 bg-[#141b3a] p-4 shadow-2xl"
          >
            {modal.kind === "qr" && (
              <div className="flex flex-col items-center text-center">
                <div className="text-[15px] font-extrabold">امسح للاتصال</div>
                <div dir="ltr" className="mt-0.5 text-[11px] font-bold text-cyan-300">{creds.ssid}</div>
                <div className="mt-3 rounded-[18px] bg-white p-3">
                  <QRCodeSVG value={payload} size={176} fgColor="#0b1020" bgColor="#ffffff" level="M" />
                </div>
                <p className="mt-3 text-[10px] leading-relaxed text-slate-400">
                  افتح كاميرا الجهاز الآخر ووجّهها إلى هذا الباركود للانضمام إلى الشبكة.
                </p>
                <button type="button" onClick={() => setModal(null)} className="mt-3 w-full rounded-2xl bg-gradient-to-br from-cyan-400 to-violet-500 py-2.5 text-[12px] font-bold">
                  إغلاق
                </button>
              </div>
            )}
            {(modal.kind === "remove" || modal.kind === "fix") && (
              <div>
                <div className="text-[15px] font-extrabold">{modal.kind === "remove" ? "حذف الجهاز" : "إزالة الأجهزة الزائدة"}</div>
                <p className="mt-2 text-[10.5px] leading-relaxed text-slate-400">
                  {modal.kind === "remove"
                    ? `لا يسمح أندرويد للتطبيقات العادية بفصل جهاز واحد فقط. لحذف «${devName(modal.dev)}» ستُعاد تشغيل نقطة الاتصال بكلمة سر جديدة. ستنقطع الأجهزة الأخرى أيضاً ويمكنها العودة بمسح الباركود الجديد.`
                    : "ستُعاد تشغيل نقطة الاتصال بكلمة سر جديدة. ستنقطع كل الأجهزة ويمكنها العودة بمسح الباركود الجديد."}
                </p>
                <div className="mt-3.5 flex gap-2">
                  <button type="button" onClick={() => setModal(null)} className="flex-1 rounded-xl border border-white/15 bg-white/5 py-2 text-[11px] font-bold text-slate-300">
                    إلغاء
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      setModal(null);
                      restart();
                    }}
                    className="flex-[1.3] rounded-xl border border-red-400/40 bg-red-400/15 py-2 text-[11px] font-bold text-red-300"
                  >
                    حذف
                  </button>
                </div>
              </div>
            )}
            {modal.kind === "rename" && (
              <RenameForm
                initial={modal.value}
                onCancel={() => setModal(null)}
                onSave={(v) => {
                  const id = modal.dev.id;
                  setDevices((prev) => prev.map((d) => (d.id === id ? { ...d, alias: v.trim() || undefined } : d)));
                  setModal(null);
                }}
              />
            )}
          </div>
        </div>
      )}

      {toast && (
        <div className="absolute inset-x-0 bottom-3 flex justify-center animate-pop">
          <span className="flex items-center gap-1.5 rounded-full bg-slate-100 px-3.5 py-1.5 text-[10.5px] font-bold text-slate-900 shadow-lg">
            <Check className="h-3 w-3 text-emerald-600" />
            {toast}
          </span>
        </div>
      )}
        </div>
      </div>
      {/* الرأس */}
      <div className="flex items-center gap-2.5">
        <img src={appIcon} alt="" className="h-9 w-9 rounded-[10px]" />
        <div className="min-w-0 flex-1">
          <div className="text-[18px] font-extrabold leading-none">mywifi</div>
          <div className="mt-1 truncate text-[9px] text-slate-400">شارك واي فاي هاتفك بلمسة واحدة</div>
        </div>
        <span className={cn("rounded-full px-2.5 py-1 text-[10px] font-bold", chip.c)}>● {chip.t}</span>
      </div>

      {/* بطاقة الهاتف */}
      <Card className="mt-3.5">
        <div className="flex items-center gap-2.5">
          <span className="grid h-9 w-9 place-items-center rounded-full bg-cyan-400/15 text-cyan-300">
            <Smartphone className="h-[18px] w-[18px]" />
          </span>
          <div className="min-w-0">
            <div dir="ltr" className="truncate text-start text-[13px] font-bold">{MODEL}</div>
            <div className="mt-0.5 text-[10px] text-slate-400">أندرويد 14 (API 34)</div>
          </div>
        </div>
        <div className="my-2.5 h-px bg-white/10" />
        <div className="flex items-center gap-1.5">
          <Info className="h-3.5 w-3.5 text-slate-500" />
          <span className="text-[10px] text-slate-400">رقم ID</span>
          <span dir="ltr" className="ms-auto truncate font-mono text-[10.5px] font-bold">{PHONE_ID}</span>
          <IconBtn label="نسخ" onClick={() => copy(PHONE_ID)}>
            <Copy className="h-3.5 w-3.5" />
          </IconBtn>
        </div>
      </Card>

      {/* زر التشغيل */}
      <Card className="mt-3 flex flex-col items-center !py-3">
        <div className="relative h-[170px] w-[170px]">
          <Pulse active={hs !== "off"} color={hs === "starting" ? "#fbbf24" : "#22d3ee"} />
          <button
            type="button"
            onClick={power}
            aria-label="تشغيل / إيقاف نقطة الاتصال"
            className={cn(
              "absolute left-1/2 top-1/2 grid h-[84px] w-[84px] -translate-x-1/2 -translate-y-1/2 place-items-center rounded-full text-white shadow-xl transition active:scale-90",
              hs === "on" && "bg-gradient-to-br from-cyan-400 to-violet-500 shadow-cyan-500/40",
              hs === "starting" && "bg-gradient-to-br from-amber-400 to-orange-500 shadow-amber-500/40",
              hs === "off" && "bg-gradient-to-br from-[#2b3763] to-[#1b2347] text-slate-300",
            )}
          >
            <Power className="h-9 w-9" />
          </button>
        </div>
        <div className="text-[15px] font-extrabold">نقطة الاتصال</div>
        <div className="mt-1 text-center text-[10.5px] text-slate-400">
          {hs === "off" && "متوقفة — اضغط الزر للتشغيل"}
          {hs === "starting" && "جارٍ تشغيل نقطة الاتصال…"}
          {hs === "on" && "تعمل — يمكن للأجهزة الأخرى الاتصال الآن"}
        </div>
      </Card>

      {on && (
        <>
          {/* البيانات + الباركود */}
          <Card className="mt-3 flex gap-3 animate-rise">
            <div className="min-w-0 flex-1">
              <div className="text-[9.5px] text-slate-400">اسم نقطة الاتصال</div>
              <div className="mt-1 flex items-center gap-1">
                <span dir="ltr" className="min-w-0 flex-1 break-all text-start text-[13px] font-extrabold leading-tight">{creds.ssid}</span>
                <IconBtn label="نسخ" onClick={() => copy(creds.ssid)}>
                  <Copy className="h-3.5 w-3.5" />
                </IconBtn>
              </div>
              <div className="mt-3 text-[9.5px] text-slate-400">كلمة السر</div>
              <div className="mt-1 flex items-center gap-1">
                <span dir="ltr" className="min-w-0 flex-1 break-all text-start font-mono text-[11.5px] font-extrabold leading-tight">
                  {showPass ? creds.pass : "•".repeat(creds.pass.length)}
                </span>
                <IconBtn label="إظهار/إخفاء" onClick={() => setShowPass((v) => !v)}>
                  {showPass ? <EyeOff className="h-3.5 w-3.5" /> : <Eye className="h-3.5 w-3.5" />}
                </IconBtn>
                <IconBtn label="نسخ" onClick={() => copy(creds.pass)}>
                  <Copy className="h-3.5 w-3.5" />
                </IconBtn>
              </div>
            </div>
            <div className="flex shrink-0 flex-col items-center">
              <button
                type="button"
                aria-label="تكبير الباركود"
                onClick={() => (full ? flash(`تم بلوغ الحد الأقصى (${devices.length}/${limit})`) : setModal({ kind: "qr" }))}
                className="relative rounded-[14px] bg-white p-[6px] transition active:scale-95"
              >
                <QRCodeSVG value={payload} size={70} fgColor="#0b1020" bgColor="#ffffff" level="M" />
                {full && (
                  <span className="absolute inset-0 grid place-items-center rounded-[14px] bg-[#0b1020]/90 text-amber-400">
                    <Lock className="h-6 w-6" />
                  </span>
                )}
              </button>
              <span className="mt-1.5 text-[9px] text-slate-500">اضغط للتكبير</span>
            </div>
          </Card>

          {/* الأجهزة المتصلة */}
          <Card className="mt-3 animate-rise !p-3.5">
            <div className="flex items-center gap-2">
              <Users className="h-[18px] w-[18px] text-cyan-300" />
              <span className="flex-1 text-[13px] font-extrabold">الأجهزة المتصلة</span>
              <span className={cn("rounded-full px-2 py-0.5 text-[10px] font-bold", countColor)}>
                {devices.length}/{limit}
              </span>
              <IconBtn label="تحديث" onClick={() => flash("جارٍ البحث عن الأجهزة…")}>
                <RefreshCw className="h-3.5 w-3.5" />
              </IconBtn>
            </div>
            <div className="my-2.5 h-px bg-white/10" />

            {/* الحد الأقصى */}
            <div className="flex items-center gap-2">
              <div className="min-w-0 flex-1">
                <div className="text-[11.5px] font-bold">الحد الأقصى للأجهزة</div>
                <div className="mt-0.5 text-[9.5px] text-slate-400">حدّد كم جهازاً تريد أن يتصل.</div>
              </div>
              <IconBtn label="إنقاص" onClick={() => setLimit((l) => Math.max(1, l - 1))}>
                <Minus className="h-3.5 w-3.5" />
              </IconBtn>
              <span className="w-5 text-center text-[16px] font-extrabold text-cyan-300">{limit}</span>
              <IconBtn label="زيادة" onClick={() => setLimit((l) => Math.min(10, l + 1))}>
                <Plus className="h-3.5 w-3.5" />
              </IconBtn>
            </div>

            <div className="mt-3 flex items-center gap-2">
              <div className="min-w-0 flex-1">
                <div className="text-[11.5px] font-bold">فرض الحد تلقائياً</div>
                <div className="mt-0.5 text-[9.5px] leading-snug text-slate-400">يعيد تشغيل النقطة بكلمة سر جديدة عند تجاوز الحد.</div>
              </div>
              <button
                type="button"
                role="switch"
                aria-checked={auto}
                aria-label="فرض الحد تلقائياً"
                onClick={() => setAuto((v) => !v)}
                className={cn("relative h-5 w-9 shrink-0 rounded-full transition", auto ? "bg-cyan-400/50" : "bg-white/20")}
              >
                <span
                  className={cn(
                    "absolute top-0.5 h-4 w-4 rounded-full transition-all",
                    auto ? "end-0.5 bg-cyan-300" : "end-[18px] bg-slate-400",
                  )}
                />
              </button>
            </div>

            {over && (
              <div className="mt-3 rounded-[14px] border border-amber-400/30 bg-amber-400/10 p-2.5 animate-rise">
                <div className="flex items-center gap-2 text-[11px] font-bold">
                  <TriangleAlert className="h-4 w-4 shrink-0 text-amber-400" />
                  متصل {devices.length} أجهزة — والحد المسموح {limit}.
                </div>
                <button
                  type="button"
                  onClick={() => setModal({ kind: "fix" })}
                  className="mt-2 w-full rounded-xl border border-white/15 bg-white/5 py-2 text-[11px] font-bold text-amber-300 active:scale-[0.98]"
                >
                  إزالة الأجهزة الزائدة
                </button>
              </div>
            )}

            <div className="my-2.5 h-px bg-white/10" />

            {devices.length === 0 ? (
              <p className="px-2 py-3 text-center text-[10.5px] leading-relaxed text-slate-500">
                جارٍ البحث عن الأجهزة…<br />امسح الباركود من جهاز آخر.
              </p>
            ) : (
              <ul className="space-y-1.5">
                {devices.map((d) => (
                  <li key={d.id} className="flex animate-pop items-center gap-2 rounded-[14px] bg-white/[0.05] py-2 ps-2.5 pe-1.5">
                    <span className="grid h-8 w-8 shrink-0 place-items-center rounded-full bg-cyan-400/15 text-cyan-300">
                      <Smartphone className="h-4 w-4" />
                    </span>
                    <div className="min-w-0 flex-1">
                      <div className="truncate text-[12px] font-bold">{devName(d)}</div>
                      <div dir="ltr" className="mt-0.5 truncate text-start font-mono text-[9.5px] text-slate-400">{d.ip}</div>
                    </div>
                    <IconBtn label="تغيير الاسم" onClick={() => setModal({ kind: "rename", dev: d, value: d.alias ?? d.name ?? "" })}>
                      <Pencil className="h-3.5 w-3.5" />
                    </IconBtn>
                    <IconBtn label="حذف الجهاز" tone="danger" onClick={() => setModal({ kind: "remove", dev: d })}>
                      <Trash2 className="h-3.5 w-3.5" />
                    </IconBtn>
                  </li>
                ))}
              </ul>
            )}
          </Card>
        </>
      )}

      <div className="mt-3 flex gap-2 rounded-[14px] bg-white/[0.05] p-3 text-[9.5px] leading-relaxed text-slate-400">
        <Info className="mt-px h-3.5 w-3.5 shrink-0 text-slate-500" />
        نقطة الاتصال محلية فقط (بدون مشاركة إنترنت). اسم الشبكة وكلمة السر يولّدهما أندرويد تلقائياً.
      </div>

    </div>
  );
}

function RenameForm({ initial, onSave, onCancel }: { initial: string; onSave: (v: string) => void; onCancel: () => void }) {
  const [v, setV] = useState(initial);
  return (
    <div>
      <div className="text-[15px] font-extrabold">تسمية الجهاز</div>
      <input
        autoFocus
        value={v}
        maxLength={28}
        onChange={(e) => setV(e.target.value)}
        placeholder="اسم الجهاز"
        className="mt-3 w-full rounded-xl border border-white/20 bg-white/10 px-3 py-2.5 text-[13px] text-white outline-none placeholder:text-slate-500 focus:border-cyan-400/60"
      />
      <div className="mt-3.5 flex gap-2">
        <button type="button" onClick={onCancel} className="flex-1 rounded-xl border border-white/15 bg-white/5 py-2 text-[11px] font-bold text-slate-300">
          إلغاء
        </button>
        <button type="button" onClick={() => onSave(v)} className="flex-[1.3] rounded-xl bg-gradient-to-br from-cyan-400 to-violet-500 py-2 text-[11px] font-bold">
          حفظ
        </button>
      </div>
    </div>
  );
}

/* ------------------------------------------------------------------ إطار الهاتف */

export default function AppDemo() {
  const [stage, setStage] = useState<"scan" | "home">("scan");
  const [run, setRun] = useState(0);

  return (
    <div className="relative mx-auto w-[318px]">
      <div className="absolute -inset-10 -z-10 rounded-full bg-gradient-to-br from-cyan-500/25 via-indigo-500/20 to-violet-500/25 blur-3xl" />
      <div className="rounded-[46px] border border-white/15 bg-[#0a0e1f] p-[9px] shadow-[0_30px_80px_-20px_rgba(99,102,241,0.55)]">
        <div className="relative h-[640px] overflow-hidden rounded-[38px] bg-gradient-to-b from-[#060a18] via-[#0c1330] to-[#1a1048]">
          {/* شريط الحالة */}
          <div className="relative z-20 flex h-8 items-center justify-between px-6 text-[10px] font-bold text-white/90">
            <span dir="ltr">9:41</span>
            <span className="absolute left-1/2 top-2 h-[14px] w-[14px] -translate-x-1/2 rounded-full bg-black" />
            <span className="flex items-center gap-1">
              <Wifi className="h-3 w-3" />
              <span className="h-2.5 w-5 rounded-[3px] border border-white/70 p-px">
                <span className="block h-full w-3/4 rounded-[1px] bg-white/90" />
              </span>
            </span>
          </div>
          <div className="no-scrollbar h-[calc(100%-32px)] overflow-y-auto">
            {stage === "scan" ? (
              <ScanStage key={run} onDone={() => setStage("home")} />
            ) : (
              <HomeStage />
            )}
          </div>
        </div>
      </div>
      <button
        type="button"
        onClick={() => {
          setStage("scan");
          setRun((r) => r + 1);
        }}
        className="mx-auto mt-4 flex items-center gap-1.5 rounded-full border border-white/10 bg-white/5 px-3.5 py-1.5 text-xs text-slate-300 transition hover:bg-white/10"
      >
        <RefreshCw className="h-3.5 w-3.5" />
        إعادة التجربة من البداية
      </button>
    </div>
  );
}
