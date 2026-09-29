"use client";

import Image from "next/image";
import { GitBranch } from "lucide-react";
import { useState } from "react";
import TeamModal from "./TeamModal";

export default function Footer() {
  const [isTeamModalOpen, setIsTeamModalOpen] = useState(false);

  return (
    <>
      <footer className="bg-slate-50 dark:bg-[#0B0F17] pt-12 pb-8 px-4 border-t border-slate-200 dark:border-[#334155]">
        <div className="max-w-6xl mx-auto flex flex-col md:flex-row items-center justify-between gap-6">
          <div className="flex flex-col items-center md:items-start gap-4 text-center md:text-left">
            <div className="flex items-center gap-3">
              <Image src="/ncb_logo.png" alt="NCB" width={32} height={32} className="object-contain" />
              <Image src="/satyapraman_logo_light.jpg" alt="Satyapraman" width={32} height={32} className="object-contain dark:hidden" />
              <Image src="/satyapraman_logo_dark.jpg" alt="Satyapraman" width={32} height={32} className="object-contain hidden dark:block" />
              <span className="text-xl font-bold text-slate-900 dark:text-white tracking-wider">SATYAPRAMAN</span>
            </div>
            <p className="text-sm text-slate-600 dark:text-slate-400 max-w-sm">
              Section 63(4)(c) BSA compliant forensic evidence generator.
            </p>
          </div>
          
          <div className="flex items-center gap-6 text-sm font-medium">
            <a href="/satyapraman-release.apk" download className="text-amber-500 hover:text-amber-400">Download APK</a>
            <button onClick={() => setIsTeamModalOpen(true)} className="text-blue-500 hover:text-blue-400">View Team</button>
            <a href="https://github.com" target="_blank" rel="noreferrer" className="text-slate-500 dark:text-slate-400 hover:text-slate-900 dark:hover:text-white flex items-center gap-2">
              <GitBranch size={16} /> GitHub
            </a>
          </div>
        </div>
      </footer>

      {isTeamModalOpen && <TeamModal onClose={() => setIsTeamModalOpen(false)} />}
    </>
  );
}
