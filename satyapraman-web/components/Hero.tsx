import { Download, ShieldCheck } from "lucide-react";
import fs from "fs";
import path from "path";

export default function Hero() {
  let fileSizeMB = "28.0";
  try {
    const filePath = path.join(process.cwd(), "public", "satyapraman-release.apk");
    const stats = fs.statSync(filePath);
    fileSizeMB = (stats.size / (1024 * 1024)).toFixed(1);
  } catch (e) {}

  let version = "1.0.0-sih";
  try {
    const gradlePath = path.join(process.cwd(), "..", "app", "build.gradle.kts");
    if (fs.existsSync(gradlePath)) {
      const content = fs.readFileSync(gradlePath, "utf-8");
      const match = content.match(/versionName\s*=\s*"([^"]+)"/);
      if (match && match[1]) version = match[1];
    }
  } catch (e) {}

  return (
    <section className="min-h-screen flex flex-col items-center justify-center pt-20 pb-16 px-4 relative overflow-hidden text-center">
      
      {/* Background flare (GovTech Style) */}
      <div className="absolute top-1/4 left-1/2 -translate-x-1/2 w-[600px] h-[600px] rounded-full bg-gradient-to-r from-emerald-500/10 to-amber-500/10 blur-3xl pointer-events-none" />

      {/* Top Badge */}
      <div className="mb-6 animate-in slide-in-from-bottom-4 fade-in duration-700">
        <span className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-slate-800/80 border border-slate-700 text-xs font-mono font-bold text-amber-500 tracking-widest">
          <ShieldCheck size={14} />
          BSA SECTION 63(4)(C) COMPLIANT
        </span>
      </div>

      {/* Main Heading */}
      <h1 className="font-extrabold text-[clamp(40px,7vw,96px)] leading-[1.05] tracking-tight text-slate-900 dark:text-white max-w-4xl mb-6 animate-in slide-in-from-bottom-6 fade-in duration-700 delay-100">
        Scan narcotics. <br />
        <span className="text-transparent bg-clip-text bg-gradient-to-r from-amber-500 to-emerald-500 dark:from-amber-500 dark:to-emerald-400">
          Seal the evidence.
        </span>
      </h1>

      {/* Subheading */}
      <p className="text-[clamp(16px,1.5vw,20px)] text-slate-600 dark:text-slate-400 max-w-2xl mx-auto mb-12 leading-relaxed animate-in slide-in-from-bottom-6 fade-in duration-700 delay-200">
        Built for the Narcotics Control Bureau (SIH26231). A 100% standalone Android companion that eliminates subjective color bias and generates cryptographically signed court-admissible PDFs on-device.
      </p>

      {/* Download/Launch Action */}
      <div className="flex flex-col items-center gap-6 animate-in slide-in-from-bottom-6 fade-in duration-700 delay-300 z-10">
        
        <div className="flex flex-col sm:flex-row items-center gap-4">
          <a 
            href="/dashboard" 
            className="group relative inline-flex items-center justify-center gap-3 bg-emerald-500 hover:bg-emerald-400 text-slate-950 px-8 py-5 rounded-2xl font-bold transition-all shadow-[0_0_20px_rgba(16,185,129,0.2)] hover:shadow-[0_0_40px_rgba(16,185,129,0.4)] hover:scale-105 active:scale-95 w-full sm:w-auto"
          >
            <ShieldCheck size={24} className="group-hover:-translate-y-1 transition-transform" />
            <div className="flex flex-col text-left">
              <span className="text-lg">Open Dashboard</span>
              <span className="text-[11px] font-mono opacity-80 uppercase tracking-widest">Monitor Field Scans</span>
            </div>
          </a>

          <a 
            href="/satyapraman-release.apk" 
            download
            className="group relative inline-flex items-center justify-center gap-3 bg-slate-800 hover:bg-slate-700 border border-slate-700 text-white px-8 py-5 rounded-2xl font-bold transition-all hover:scale-105 active:scale-95 w-full sm:w-auto"
          >
            <Download size={24} className="group-hover:-translate-y-1 transition-transform" />
            <div className="flex flex-col text-left">
              <span className="text-lg">Download Android APK</span>
              <span className="text-[11px] font-mono opacity-80 uppercase tracking-widest">Version {version} ({fileSizeMB} MB)</span>
            </div>
          </a>
        </div>

        <div className="flex items-center gap-4 text-xs font-mono text-slate-500 tracking-widest uppercase mt-2">
          <div className="flex items-center gap-2">
            <span className="w-2 h-2 rounded-full bg-emerald-500 animate-pulse" /> Live Sync
          </div>
          <div className="flex items-center gap-2">
            <span className="w-2 h-2 rounded-full bg-blue-500" /> End-to-End Encrypted
          </div>
        </div>
      </div>

    </section>
  );
}
