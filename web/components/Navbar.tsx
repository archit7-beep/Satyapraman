"use client";

import Image from "next/image";
import Link from "next/link";
import { Download, Users } from "lucide-react";
import { useState } from "react";
import TeamModal from "./TeamModal";

export default function Navbar() {
  const [isTeamModalOpen, setIsTeamModalOpen] = useState(false);

  return (
    <>
      <nav className="fixed top-0 left-0 right-0 z-40 bg-[#0F172A]/90 backdrop-blur border-b border-[#334155] h-16">
        <div className="max-w-7xl mx-auto px-4 h-full flex items-center justify-between">
          <div className="flex items-center gap-4">
            <div className="flex items-center gap-2">
              <Image src="/ncb_logo.png" alt="NCB" width={36} height={36} className="object-contain" />
              <Image src="/satyapraman_logo_transparent.png" alt="SatyaPraman" width={36} height={36} className="object-contain" />
            </div>
            <div className="hidden sm:flex flex-col">
              <span className="font-bold tracking-wider text-slate-100 leading-tight">SATYAPRAMAN</span>
              <span className="text-[10px] text-slate-400 font-mono tracking-widest">NCB • MHA</span>
            </div>
          </div>

          <div className="hidden lg:flex items-center gap-6 text-sm font-medium text-slate-300">
            <Link href="/" className="hover:text-amber-500 transition-colors">Home</Link>
            <Link href="/dashboard" className="hover:text-amber-500 transition-colors font-bold text-emerald-400">Dashboard</Link>
            <Link href="#architecture" className="hover:text-amber-500 transition-colors">Architecture</Link>
            <Link href="#engine" className="hover:text-amber-500 transition-colors">Colorimetry</Link>
            <button onClick={() => setIsTeamModalOpen(true)} className="hover:text-amber-500 transition-colors flex items-center gap-1">
              <Users size={16} /> Team
            </button>
          </div>

          <div className="flex items-center gap-3">
            <a 
              href="/satyapraman-release.apk" 
              download 
              className="bg-[#F59E0B] hover:bg-amber-600 text-slate-950 font-bold px-4 py-2 rounded-lg text-sm flex items-center gap-2 transition-colors"
            >
              <Download size={16} />
              <span className="hidden sm:inline">Download APK v1.0</span>
              <span className="sm:hidden">APK</span>
            </a>
          </div>
        </div>
      </nav>

      {isTeamModalOpen && <TeamModal onClose={() => setIsTeamModalOpen(false)} />}
    </>
  );
}
