import { Zap, Focus, ActivitySquare, ShieldCheck, Smartphone, Database, Server } from "lucide-react";

export default function FeaturesGrid() {
  return (
    <section className="py-24 px-4 bg-slate-50 dark:bg-[#0F172A]">
      <div className="max-w-6xl mx-auto">
        <div className="mb-16 text-center">
          <span className="text-amber-500 font-bold text-xs tracking-widest uppercase mb-4 block">
            System Architecture
          </span>
          <h2 className="text-[clamp(32px,5vw,56px)] font-extrabold text-slate-900 dark:text-white leading-tight tracking-tight mb-4">
            Four Core Pillars. <br />
            <span className="text-slate-400 dark:text-slate-500">Zero Dependencies.</span>
          </h2>
        </div>
        
        <div className="grid grid-cols-1 md:grid-cols-12 gap-6">
          
          {/* Card 1: Flash Normalization */}
          <div className="col-span-1 md:col-span-7 bg-white dark:bg-[#1E293B] border border-slate-200 dark:border-[#334155] rounded-3xl p-8 relative overflow-hidden group shadow-sm hover:shadow-md transition-shadow">
            <div className="absolute top-0 right-0 w-64 h-64 bg-amber-500/5 rounded-full blur-3xl group-hover:bg-amber-500/10 transition-colors" />
            <div className="relative z-10 flex flex-col h-full">
              <div className="flex items-center gap-3 mb-6">
                <span className="p-3 bg-amber-500/10 text-amber-500 rounded-xl"><Zap size={24} /></span>
                <span className="font-mono text-xs font-bold text-amber-500 tracking-widest">ALGORITHM 01</span>
              </div>
              <h3 className="text-2xl font-bold text-slate-900 dark:text-white mb-3">Differential Flash Normalization</h3>
              <p className="text-slate-600 dark:text-slate-400 leading-relaxed max-w-md mb-8">
                Subtracts ambient illumination from an active torch strobe (Idiff = Iflash - Iambient) in 120ms to eliminate daylight and streetlight variance without physical calibration cards.
              </p>
              <div className="mt-auto flex items-center justify-between text-xs font-mono text-slate-500 pt-6 border-t border-slate-700/50">
                <span>Color Space: CIE L*a*b*</span>
                <span>Distance: CIEDE2000 (ΔE00)</span>
              </div>
            </div>
          </div>

          {/* Card 2: Glare Rejection */}
          <div className="col-span-1 md:col-span-5 bg-white dark:bg-[#1E293B] border border-slate-200 dark:border-[#334155] rounded-3xl p-8 relative overflow-hidden group shadow-sm hover:shadow-md transition-shadow">
            <div className="absolute top-0 right-0 w-64 h-64 bg-blue-500/5 rounded-full blur-3xl group-hover:bg-blue-500/10 transition-colors" />
            <div className="relative z-10 flex flex-col h-full">
              <div className="flex items-center gap-3 mb-6">
                <span className="p-3 bg-blue-500/10 text-blue-500 rounded-xl"><Focus size={24} /></span>
                <span className="font-mono text-xs font-bold text-blue-500 tracking-widest">ALGORITHM 02</span>
              </div>
              <h3 className="text-2xl font-bold text-slate-900 dark:text-white mb-3">Meniscus Glare Rejection</h3>
              <p className="text-slate-600 dark:text-slate-400 leading-relaxed mb-8">
                Automated saturation & luminance thresholding masks out reflections on crinkled plastic pouches, extracting only the homogenous liquid core.
              </p>
              <div className="mt-auto pt-6 border-t border-slate-700/50">
                <span className="text-xs font-mono text-slate-500">Engine: OpenCV Android SDK 4.10</span>
              </div>
            </div>
          </div>

          {/* Card 3: Kinetic Tracking */}
          <div className="col-span-1 md:col-span-5 bg-white dark:bg-[#1E293B] border border-slate-200 dark:border-[#334155] rounded-3xl p-8 relative overflow-hidden group shadow-sm hover:shadow-md transition-shadow">
            <div className="absolute top-0 left-0 w-64 h-64 bg-emerald-500/5 rounded-full blur-3xl group-hover:bg-emerald-500/10 transition-colors" />
            <div className="relative z-10 flex flex-col h-full">
              <div className="flex items-center gap-3 mb-6">
                <span className="p-3 bg-emerald-500/10 text-emerald-500 rounded-xl"><ActivitySquare size={24} /></span>
                <span className="font-mono text-xs font-bold text-emerald-500 tracking-widest">KINETICS 03</span>
              </div>
              <h3 className="text-2xl font-bold text-slate-900 dark:text-white mb-3">10-Second Reaction Tracking</h3>
              <p className="text-slate-600 dark:text-slate-400 leading-relaxed mb-8">
                Continuous 5 Hz color sampling maps the rate of chemical reaction (dE/dt) to differentiate cross-reacting substances sharing identical terminal hues.
              </p>
              <div className="mt-auto pt-6 border-t border-slate-700/50">
                <span className="text-xs font-mono text-slate-500">Target Kits: Marquis, Scott, Mandelin</span>
              </div>
            </div>
          </div>

          {/* Card 4: Chain of Custody */}
          <div className="col-span-1 md:col-span-7 bg-white dark:bg-[#1E293B] border border-slate-200 dark:border-[#334155] rounded-3xl p-8 relative overflow-hidden group shadow-sm hover:shadow-md transition-shadow">
            <div className="absolute top-0 right-0 w-64 h-64 bg-purple-500/5 rounded-full blur-3xl group-hover:bg-purple-500/10 transition-colors" />
            <div className="relative z-10 flex flex-col h-full">
              <div className="flex items-center gap-3 mb-6">
                <span className="p-3 bg-purple-500/10 text-purple-500 rounded-xl"><ShieldCheck size={24} /></span>
                <span className="font-mono text-xs font-bold text-purple-500 tracking-widest">COMPLIANCE 04</span>
              </div>
              <h3 className="text-2xl font-bold text-slate-900 dark:text-white mb-3">Hardware-Backed Chain of Custody</h3>
              <p className="text-slate-600 dark:text-slate-400 leading-relaxed max-w-md mb-8">
                Android KeyStore / StrongBox ECDSA P-256 signs raw sensor bytes, GNSS coordinates, and NTP timestamps into an immutable court-admissible certificate under Section 63(4)(c) BSA.
              </p>
              <div className="mt-auto flex items-center justify-between text-xs font-mono text-slate-500 pt-6 border-t border-slate-700/50">
                <span>Database: Room + SQLCipher (AES-256)</span>
                <span>Root of Trust: Android TEE</span>
              </div>
            </div>
          </div>

        </div>
      </div>
    </section>
  );
}
