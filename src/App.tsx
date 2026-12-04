import { Nav, Hero } from "@/components/Hero";
import { Steps, Features, Reality, Structure, Footer } from "@/components/Sections";

export default function App() {
  return (
    <div className="relative min-h-screen overflow-x-clip bg-[#060a18] text-slate-50">
      {/* خلفية متدرجة */}
      <div aria-hidden className="pointer-events-none absolute inset-x-0 top-0 -z-0 h-[900px] overflow-hidden">
        <div className="absolute -top-40 start-1/2 h-[560px] w-[900px] -translate-x-1/2 rounded-full bg-indigo-600/20 blur-[120px]" />
        <div className="absolute -top-20 -end-40 h-[420px] w-[420px] rounded-full bg-cyan-500/15 blur-[110px]" />
        <div className="absolute top-60 -start-40 h-[420px] w-[420px] rounded-full bg-violet-600/15 blur-[110px]" />
      </div>

      <div className="relative z-10">
        <Nav />
        <main>
          <Hero />
          <Steps />
          <Features />
          <Reality />
          <Structure />
        </main>
        <Footer />
      </div>
    </div>
  );
}
