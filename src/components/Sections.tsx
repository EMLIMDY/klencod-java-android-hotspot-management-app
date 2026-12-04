import type { ReactNode } from "react";
import {
  Bell,
  CircleCheck,
  Download,
  FolderTree,
  Gauge,
  GitBranch,
  Hammer,
  Languages,
  QrCode,
  Radar,
  Shield,
  Smartphone,
  Trash2,
  TriangleAlert,
  Users,
  Wifi,
} from "lucide-react";
import { downloadAsset } from "@/lib/download";
import { cn } from "@/utils/cn";

function SectionTitle({ id, kicker, title, sub }: { id?: string; kicker: string; title: string; sub?: string }) {
  return (
    <div id={id} className="mx-auto mb-12 max-w-2xl scroll-mt-24 text-center">
      <span className="text-sm font-bold text-cyan-300">{kicker}</span>
      <h2 className="mt-2 text-3xl font-extrabold sm:text-4xl">{title}</h2>
      {sub && <p className="mt-4 leading-relaxed text-slate-400">{sub}</p>}
    </div>
  );
}

/* ----------------------------------------------------------------- الخطوات */

const steps = [
  { icon: Download, t: "حمّل الـ ZIP", d: "اضغط زر التحميل في أعلى الصفحة واحفظ mywifi.zip على هاتفك." },
  { icon: FolderTree, t: "استورده في Klencod IDE", d: "أنشئ مشروعاً من ملف ZIP — الهيكل مطابق لمشاريع Klencod (app/module.toml و.platform)." },
  { icon: GitBranch, t: "اضغط «بناء APK»", d: "يعمل ملف build-android.yml على GitHub Actions (JDK 17 + Android SDK 34) ويُخرج app-debug.apk." },
  { icon: Smartphone, t: "ثبّته وافتح mywifi", d: "امنح الصلاحية عند الطلب، ثم اضغط زر التشغيل وامسح الباركود من الجهاز الآخر." },
];

export function Steps() {
  return (
    <section className="mx-auto max-w-6xl px-5 py-20">
      <SectionTitle id="steps" kicker="طريقة البناء" title="٤ خطوات من الـ ZIP إلى التطبيق" />
      <ol className="grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
        {steps.map((s, i) => (
          <li key={s.t} className="glass relative overflow-hidden rounded-3xl p-6 transition hover:-translate-y-1 hover:bg-white/[0.08]">
            <span className="absolute -start-2 -top-4 select-none text-[88px] font-extrabold leading-none text-white/[0.05]">{i + 1}</span>
            <span className="relative grid h-12 w-12 place-items-center rounded-2xl bg-gradient-to-br from-cyan-400/25 to-violet-500/25 text-cyan-200">
              <s.icon className="h-6 w-6" />
            </span>
            <h3 className="relative mt-5 text-lg font-bold">{s.t}</h3>
            <p className="relative mt-2 text-sm leading-relaxed text-slate-400">{s.d}</p>
          </li>
        ))}
      </ol>
      <div className="mt-8 text-center">
        <button
          type="button"
          onClick={() => downloadAsset("zip")}
          className="inline-flex items-center gap-2 rounded-xl border border-white/15 bg-white/5 px-5 py-3 text-sm font-bold transition hover:bg-white/10"
        >
          <Download className="h-4 w-4 text-cyan-300" />
          تحميل mywifi.zip
        </button>
      </div>
    </section>
  );
}

/* ----------------------------------------------------------------- المميزات */

const features = [
  { icon: Smartphone, t: "يتعرف على الهاتف أولاً", d: "الطراز، إصدار أندرويد، دعم الواي فاي، خدمة الموقع والصلاحيات — بشاشة فحص متحركة." },
  { icon: Wifi, t: "تشغيل نقطة الاتصال بلمسة", d: "زر تشغيل كبير يعتمد على الواجهة الرسمية startLocalOnlyHotspot (أندرويد 8+)." },
  { icon: QrCode, t: "باركود صغير يتكبّر", d: "اضغط عليه فيُكبَّر مع رفع سطوع الشاشة، ويتصل به أي هاتف بكاميرته مباشرة." },
  { icon: Users, t: "الأجهزة المتصلة بأسمائها", d: "IP وMAC (إن سمح النظام) واسم الجهاز تلقائياً أو بتسميتك أنت، مع رقم ID للهاتف." },
  { icon: Trash2, t: "حذف أي جهاز", d: "يفصل الجهاز ويمنع عودته بتوليد كلمة سر جديدة — شرح الآلية في قسم حدود أندرويد." },
  { icon: Gauge, t: "تحديد عدد الأجهزة", d: "من 1 إلى 10: يُقفل الباركود عند الاكتمال، وينبّه عند التجاوز، مع فرض تلقائي اختياري." },
  { icon: Bell, t: "تعمل في الخلفية", d: "خدمة أمامية بإشعار وزر إيقاف، فلا تنطفئ النقطة عند إغلاق التطبيق." },
  { icon: Languages, t: "عربي RTL + إنجليزي", d: "تصميم داكن بتدرجات حديثة، يتبدل تلقائياً حسب لغة الهاتف." },
];

export function Features() {
  return (
    <section className="mx-auto max-w-6xl px-5 py-20">
      <SectionTitle
        id="features"
        kicker="المميزات"
        title="كل ما طلبته، بتصميم جميل"
        sub="واجهة داكنة زجاجية بتدرجات سماوية وبنفسجية، رسوم متحركة سلسة، وكود Java نظيف مقسّم إلى ملفات واضحة."
      />
      <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
        {features.map((f) => (
          <div key={f.t} className="glass group rounded-3xl p-6 transition hover:-translate-y-1 hover:bg-white/[0.08]">
            <span className="grid h-11 w-11 place-items-center rounded-2xl bg-white/[0.07] text-cyan-300 transition group-hover:bg-gradient-to-br group-hover:from-cyan-400 group-hover:to-violet-500 group-hover:text-white">
              <f.icon className="h-5 w-5" />
            </span>
            <h3 className="mt-4 font-bold">{f.t}</h3>
            <p className="mt-2 text-sm leading-relaxed text-slate-400">{f.d}</p>
          </div>
        ))}
      </div>
    </section>
  );
}

/* ----------------------------------------------------------------- الصراحة التقنية */

type Tag = "full" | "workaround";
const reality: { icon: typeof Wifi; t: string; tag: Tag; d: ReactNode }[] = [
  {
    icon: Wifi,
    t: "تشغيل النقطة + الاسم + كلمة السر",
    tag: "full",
    d: (
      <>
        يعمل عبر <code>startLocalOnlyHotspot()</code> الرسمية. الاسم وكلمة السر <b>يولّدهما أندرويد</b> ولا يستطيع أي تطبيق عادي تغييرهما،
        والنقطة <b>محلية بلا مشاركة إنترنت</b>.
      </>
    ),
  },
  {
    icon: QrCode,
    t: "باركود الاتصال",
    tag: "full",
    d: <>صيغة <code dir="ltr">WIFI:T:WPA;S:name;P:pass;;</code> القياسية — يمسحها أي هاتف حديث بالكاميرا ويتصل مباشرة.</>,
  },
  {
    icon: Radar,
    t: "الأجهزة المتصلة وأسماؤها",
    tag: "workaround",
    d: (
      <>
        لا يوجد API عام لقائمة العملاء (SoftApCallback من واجهات النظام). لذلك يفحص التطبيق الشبكة المحلية (Ping + جدول ARP) ويحاول معرفة
        الاسم عبر mDNS وNetBIOS. عنوان MAC قد لا يظهر على أندرويد 10+، وأجهزة أندرويد لا تعلن اسمها فيمكنك <b>تسميتها يدوياً</b>.
      </>
    ),
  },
  {
    icon: Trash2,
    t: "حذف جهاز",
    tag: "workaround",
    d: (
      <>
        لا يملك التطبيق صلاحية فصل جهاز واحد. «الحذف» يعيد تشغيل النقطة <b>بكلمة سر جديدة</b>: الجهاز المحذوف لا يستطيع العودة، وبقية الأجهزة تعود
        بمسح الباركود الجديد. التطبيق يشرح ذلك بوضوح قبل التنفيذ.
      </>
    ),
  },
  {
    icon: Gauge,
    t: "تحديد عدد الأجهزة",
    tag: "workaround",
    d: (
      <>
        لا يمكن منع جهاز من الاتصال برمجياً، لذا: <b>يُقفل الباركود</b> عند اكتمال العدد، ويظهر تنبيه عند التجاوز، وخيار <b>فرض الحد تلقائياً</b> يعيد
        تشغيل النقطة بكلمة سر جديدة.
      </>
    ),
  },
  {
    icon: Shield,
    t: "الصلاحيات",
    tag: "full",
    d: (
      <>
        أندرويد 8–12: الموقع + تفعيل GPS. أندرويد 13+: «الأجهزة القريبة». التطبيق <b>لا يقرأ موقعك</b> ولا يرسل أي بيانات؛ هي شروط النظام فقط.
      </>
    ),
  },
];

const verified = [
  "بناء Gradle كامل (AGP 8.5.2 + JDK 17 + SDK 34) — BUILD SUCCESSFUL",
  "ملف APK ناتج: com.mywifi.ly · minSdk 26 · targetSdk 34",
  "اختبار توليد الباركود وتحليل حزم mDNS وNetBIOS (بما فيها العربية)",
];

export function Reality() {
  return (
    <section className="mx-auto max-w-6xl px-5 py-20">
      <SectionTitle
        id="reality"
        kicker="الصراحة التقنية"
        title="ما الذي يسمح به أندرويد فعلاً؟"
        sub="أندرويد يحمي نقطة الاتصال من التطبيقات العادية. لذلك صُمّمت كل ميزة بأفضل طريقة ممكنة بدون روت ولا صلاحيات نظام — وهذا ما يعمل وما يعمل بحل بديل."
      />

      <div className="grid gap-5 md:grid-cols-2 lg:grid-cols-3">
        {reality.map((r) => (
          <article key={r.t} className="glass flex flex-col rounded-3xl p-6">
            <div className="flex items-center gap-3">
              <span className="grid h-10 w-10 shrink-0 place-items-center rounded-xl bg-white/[0.07] text-cyan-300">
                <r.icon className="h-5 w-5" />
              </span>
              <h3 className="font-bold leading-snug">{r.t}</h3>
            </div>
            <span
              className={cn(
                "mt-4 inline-flex w-fit items-center gap-1.5 rounded-full px-3 py-1 text-xs font-bold",
                r.tag === "full" ? "bg-emerald-400/15 text-emerald-300" : "bg-amber-400/15 text-amber-300",
              )}
            >
              {r.tag === "full" ? <CircleCheck className="h-3.5 w-3.5" /> : <TriangleAlert className="h-3.5 w-3.5" />}
              {r.tag === "full" ? "يعمل كاملاً" : "يعمل بحل بديل"}
            </span>
            <p className="mt-3 text-sm leading-relaxed text-slate-400 [&_b]:text-slate-200 [&_code]:rounded [&_code]:bg-white/10 [&_code]:px-1.5 [&_code]:py-0.5 [&_code]:font-mono [&_code]:text-[12px] [&_code]:text-cyan-200">
              {r.d}
            </p>
          </article>
        ))}
      </div>

      <div className="mt-8 grid gap-5 lg:grid-cols-2">
        <div className="rounded-3xl border border-emerald-400/20 bg-emerald-400/[0.06] p-6">
          <h3 className="flex items-center gap-2 font-bold text-emerald-300">
            <Hammer className="h-5 w-5" />
            ما تم التحقق منه قبل التسليم
          </h3>
          <ul className="mt-4 space-y-2.5 text-sm text-slate-300">
            {verified.map((v) => (
              <li key={v} className="flex gap-2.5">
                <CircleCheck className="mt-0.5 h-4 w-4 shrink-0 text-emerald-400" />
                {v}
              </li>
            ))}
          </ul>
        </div>
        <div className="rounded-3xl border border-amber-400/20 bg-amber-400/[0.06] p-6">
          <h3 className="flex items-center gap-2 font-bold text-amber-300">
            <TriangleAlert className="h-5 w-5" />
            ما لم أستطع اختباره هنا
          </h3>
          <p className="mt-4 text-sm leading-relaxed text-slate-300">
            لا أملك هاتفاً حقيقياً داخل بيئة التطوير، لذلك لم يُجرَّب التطبيق على جهاز فعلي. سلوك النقطة المحلية والاكتشاف يختلف قليلاً بين
            الشركات (سامسونج، شاومي، هواوي…). جرّبه، وإن ظهر أي خلل أخبرني بطراز هاتفك وإصدار أندرويد لأعدّل الكود.
          </p>
        </div>
      </div>
    </section>
  );
}

/* ----------------------------------------------------------------- هيكل المشروع */

const tree = [
  { n: "mywifi.zip", c: "", d: 0, dir: true },
  { n: ".github/workflows/build-android.yml", c: "البناء على GitHub Actions", d: 1 },
  { n: ".platform/workspace.json", c: "إعدادات Klencod IDE", d: 1 },
  { n: "app/module.toml", c: "com.mywifi.ly · minSdk 26", d: 1 },
  { n: "app/build.gradle", c: "", d: 1 },
  { n: "app/libs/zxing-core-3.5.3.jar", c: "مكتبة الباركود (بدون إنترنت)", d: 1 },
  { n: "app/src/main/AndroidManifest.xml", c: "الصلاحيات + الخدمة", d: 1 },
  { n: "…/MainActivity.java", c: "الصلاحيات والتنقل", d: 2 },
  { n: "…/ScanScreen.java", c: "شاشة التعرف على الهاتف", d: 2 },
  { n: "…/HomeScreen.java", c: "خيار النقطة + البيانات + الأجهزة", d: 2 },
  { n: "…/HotspotController.java", c: "تشغيل / إيقاف / إعادة تشغيل", d: 2 },
  { n: "…/HotspotService.java", c: "خدمة أمامية + إشعار", d: 2 },
  { n: "…/NetworkScanner.java", c: "اكتشاف الأجهزة المتصلة", d: 2 },
  { n: "…/NameResolver.java", c: "أسماء الأجهزة (mDNS / NetBIOS)", d: 2 },
  { n: "…/QrCode.java", c: "باركود WIFI:T:WPA;…", d: 2 },
  { n: "app/src/main/res/values-ar/strings.xml", c: "النصوص العربية", d: 1 },
  { n: "gradlew · gradle/wrapper/", c: "Gradle Wrapper القياسي", d: 1 },
];

const permissions: [string, string, string][] = [
  ["CHANGE_WIFI_STATE", "", "تشغيل نقطة الاتصال"],
  ["ACCESS_FINE_LOCATION", "أندرويد 8–12", "يشترطها النظام — لا يُقرأ الموقع"],
  ["NEARBY_WIFI_DEVICES", "أندرويد 13+", "بديل الموقع على الإصدارات الأحدث"],
  ["FOREGROUND_SERVICE", "+ إشعارات", "إبقاء النقطة تعمل مع إشعار"],
  ["INTERNET", "", "فحص الشبكة المحلية فقط"],
];

export function Structure() {
  return (
    <section className="mx-auto max-w-6xl px-5 py-20">
      <SectionTitle id="structure" kicker="داخل الملف" title="هيكل المشروع والصلاحيات" />
      <div className="grid gap-6 lg:grid-cols-[1.25fr_1fr]">
        <div dir="ltr" className="glass overflow-hidden rounded-3xl">
          <div className="flex items-center gap-1.5 border-b border-white/10 px-4 py-3">
            <span className="h-3 w-3 rounded-full bg-red-400/80" />
            <span className="h-3 w-3 rounded-full bg-amber-400/80" />
            <span className="h-3 w-3 rounded-full bg-emerald-400/80" />
            <span className="ms-3 font-mono text-xs text-slate-500">project tree</span>
          </div>
          <ul className="space-y-1.5 p-5 font-mono text-[12.5px]">
            {tree.map((t) => (
              <li key={t.n} className="flex flex-wrap items-baseline gap-x-3" style={{ paddingInlineStart: t.d * 18 }}>
                <span className={t.dir ? "font-bold text-cyan-300" : "text-slate-200"}>{t.n}</span>
                {t.c && (
                  <span dir="rtl" className="font-sans text-[11.5px] text-slate-500">
                    # {t.c}
                  </span>
                )}
              </li>
            ))}
          </ul>
        </div>

        <div className="glass rounded-3xl p-6">
          <h3 className="flex items-center gap-2 font-bold">
            <Shield className="h-5 w-5 text-cyan-300" />
            الصلاحيات المستخدمة
          </h3>
          <ul className="mt-5 divide-y divide-white/[0.08]">
            {permissions.map(([p, tag, d]) => (
              <li key={p} className="py-3">
                <div className="flex flex-wrap items-center gap-2">
                  <span dir="ltr" className="font-mono text-[12px] text-cyan-200">{p}</span>
                  {tag && <span className="rounded-full bg-white/10 px-2 py-0.5 text-[11px] text-slate-300">{tag}</span>}
                </div>
                <div className="mt-1 text-sm text-slate-400">{d}</div>
              </li>
            ))}
          </ul>
        </div>
      </div>
    </section>
  );
}

export function Footer() {
  return (
    <footer className="border-t border-white/[0.07] px-5 py-12">
      <div className="mx-auto flex max-w-6xl flex-col items-center gap-5 text-center">
        <p className="max-w-lg text-sm leading-relaxed text-slate-500">
          mywifi · <span dir="ltr" className="font-mono">com.mywifi.ly</span> · أندرويد 8+ · Java · يستخدم مكتبة ZXing (Apache 2.0) لتوليد الباركود.
        </p>
        <button
          type="button"
          onClick={() => downloadAsset("zip")}
          className="flex items-center gap-2 rounded-xl bg-gradient-to-br from-cyan-400 to-violet-500 px-6 py-3 font-bold shadow-lg shadow-violet-500/25 transition hover:brightness-110 active:scale-95"
        >
          <Download className="h-4 w-4" />
          تحميل mywifi.zip
        </button>
      </div>
    </footer>
  );
}
