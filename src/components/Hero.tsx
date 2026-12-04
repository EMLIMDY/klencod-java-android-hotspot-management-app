import { Download, FileArchive, Package, Wifi } from "lucide-react";
import { ASSETS, downloadAsset } from "@/lib/download";
import appIcon from "@/assets/app-icon.png";
import AppDemo from "@/components/AppDemo";

export function Nav() {
  return (
    <header className="sticky top-0 z-40 border-b border-white/[0.07] bg-[#060a18]/70 backdrop-blur-xl">
      <div className="mx-auto flex max-w-6xl items-center gap-3 px-5 py-3">
        <img src={appIcon} alt="mywifi" className="h-9 w-9 rounded-[11px]" />
        <span className="text-lg font-extrabold tracking-wide">mywifi</span>
        <nav className="ms-6 hidden items-center gap-6 text-sm text-slate-400 md:flex">
          <a href="#steps" className="transition hover:text-white">طريقة البناء</a>
          <a href="#features" className="transition hover:text-white">المميزات</a>
          <a href="#reality" className="transition hover:text-white">حدود أندرويد</a>
          <a href="#structure" className="transition hover:text-white">هيكل المشروع</a>
        </nav>
        <button
          type="button"
          onClick={() => downloadAsset("zip")}
          className="ms-auto flex items-center gap-2 rounded-xl bg-gradient-to-br from-cyan-400 to-violet-500 px-4 py-2 text-sm font-bold text-white shadow-lg shadow-violet-500/25 transition hover:brightness-110 active:scale-95"
        >
          <Download className="h-4 w-4" />
          <span className="hidden sm:inline">تحميل ZIP</span>
          <span className="sm:hidden">ZIP</span>
        </button>
      </div>
    </header>
  );
}

const chips = ["com.mywifi.ly", "أندرويد 8+ (API 26)", "Java", "Klencod IDE", "GitHub Actions"];

export function Hero() {
  return (
    <section className="relative mx-auto grid max-w-6xl items-center gap-14 px-5 pb-20 pt-14 lg:grid-cols-[1.1fr_0.9fr] lg:pt-20">
      <div className="animate-rise">
        <span className="glass inline-flex items-center gap-2 rounded-full px-3.5 py-1.5 text-xs text-cyan-200">
          <Wifi className="h-3.5 w-3.5" />
          مشروع جاهز لـ Klencod IDE — يُبنى عبر GitHub Actions
        </span>

        <h1 className="mt-6 text-5xl font-extrabold leading-[1.15] sm:text-6xl">
          <span className="text-gradient">mywifi</span>
          <br />
          <span className="text-[0.5em] font-bold text-slate-100">شارك واي فاي هاتفك بلمسة واحدة</span>
        </h1>

        <p className="mt-6 max-w-xl text-lg leading-relaxed text-slate-400">
          يتعرف التطبيق على هاتفك أولاً، ثم يعرض لك خيار تشغيل نقطة الاتصال. بعد التشغيل ترى اسم الشبكة وكلمة السر
          و<b className="text-slate-200">باركود صغير</b> يكفي أن يمسحه أي جهاز آخر ليتصل مباشرة — مع قائمة بالأجهزة
          المتصلة ورقم الـ ID للهاتف، وإمكانية حذف أي جهاز وتحديد الحد الأقصى للأجهزة.
        </p>

        <div className="mt-8 flex flex-wrap gap-3">
          <button
            type="button"
            onClick={() => downloadAsset("zip")}
            className="group flex items-center gap-3 rounded-2xl bg-gradient-to-br from-cyan-400 via-indigo-500 to-violet-500 px-6 py-4 text-start font-bold text-white shadow-xl shadow-indigo-500/30 transition hover:-translate-y-0.5 hover:brightness-110 active:scale-[0.98]"
          >
            <FileArchive className="h-6 w-6" />
            <span className="leading-tight">
              <span className="block text-base">تحميل مشروع Klencod (ZIP)</span>
              <span className="block text-[11px] font-medium text-white/75">mywifi.zip · {ASSETS.zip.size}</span>
            </span>
          </button>

          <button
            type="button"
            onClick={() => downloadAsset("apk")}
            className="glass flex items-center gap-3 rounded-2xl px-6 py-4 text-start font-bold transition hover:-translate-y-0.5 hover:bg-white/10 active:scale-[0.98]"
          >
            <Package className="h-6 w-6 text-cyan-300" />
            <span className="leading-tight">
              <span className="block text-base">APK تجريبي جاهز</span>
              <span className="block text-[11px] font-medium text-slate-400">للتجربة السريعة · {ASSETS.apk.size}</span>
            </span>
          </button>
        </div>

        <ul className="mt-8 flex flex-wrap gap-2">
          {chips.map((c) => (
            <li key={c} dir="auto" className="rounded-lg border border-white/10 bg-white/[0.04] px-2.5 py-1 font-mono text-xs text-slate-300">
              {c}
            </li>
          ))}
        </ul>
      </div>

      <div className="relative">
        <p className="mb-5 text-center text-sm text-slate-400">
          <span className="font-bold text-cyan-300">نموذج تفاعلي</span> — جرّب التطبيق هنا: اضغط زر التشغيل، كبّر الباركود، قلّل الحد الأقصى، احذف جهازاً
        </p>
        <AppDemo />
      </div>
    </section>
  );
}
