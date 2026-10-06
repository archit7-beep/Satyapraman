"use client";

import Image from "next/image";
import { GitBranch } from "lucide-react";
import { useState } from "react";
import TeamModal from "./TeamModal";
import Link from "next/link";

export default function Footer() {
  const [isTeamModalOpen, setIsTeamModalOpen] = useState(false);

  return (
    <>
      <div className="px-8 sm:px-16 lg:px-32 xl:px-48 w-full">
        <footer className="bg-[#111113] pt-16 pb-8 px-8 sm:px-12 md:px-20 text-[#a1a1aa] font-sans rounded-t-[2.5rem]">
          <div className="max-w-6xl mx-auto">
            <div className="grid grid-cols-1 lg:grid-cols-12 gap-12 lg:gap-8 mb-16">
            
            {/* Left Column - Branding */}
            <div className="lg:col-span-5 flex flex-col items-start">
              <div className="flex items-center gap-3 mb-6">
                <Image src="/satyapraman_footer_logo.png" alt="Satyapraman" width={48} height={48} className="object-contain" />
                <span className="text-[22px] font-extrabold text-white tracking-tight">Satyapraman</span>
              </div>
              
              <p className="text-sm leading-relaxed max-w-sm mb-8 text-[#a1a1aa]">
                Section 63(4)(c) BSA compliant forensic evidence generator. Built purely on Bharatiya Nagarik Suraksha Sanhita, 2023.
              </p>
              
              <a 
                href="https://github.com/JatinWatwani/SIH26231-Satyapraman" 
                target="_blank" 
                rel="noreferrer" 
                className="flex items-center gap-2.5 px-4 py-2 rounded-xl border border-[#3f3f46] hover:bg-[#27272a] text-sm text-[#e4e4e7] font-medium transition-colors"
              >
                <GitBranch size={16} /> Star on GitHub
              </a>
            </div>

            {/* Middle Columns */}
            <div className="lg:col-span-7 flex flex-col sm:flex-row gap-16 sm:gap-24 lg:gap-32">
              {/* Product */}
              <div className="flex flex-col">
                <h4 className="text-xs font-bold text-[#52525b] uppercase tracking-widest mb-6">Product</h4>
                <div className="flex flex-col gap-4 text-sm font-medium">
                  <Link href="/dashboard" className="hover:text-white transition-colors">Dashboard</Link>
                  <Link href="/case-logs" className="hover:text-white transition-colors">Case Logs</Link>
                  <Link href="/test-kits" className="hover:text-white transition-colors">Test Kits</Link>
                </div>
              </div>

              {/* Team */}
              <div className="flex flex-col">
                <h4 className="text-xs font-bold text-[#52525b] uppercase tracking-widest mb-6">Team</h4>
                <div className="flex flex-col gap-4 text-sm font-medium">
                  <button onClick={() => setIsTeamModalOpen(true)} className="text-left hover:text-white transition-colors">Contact Us</button>
                  <span className="text-left cursor-default">Team Claudes Plan</span>
                  <span className="flex items-center gap-2">Built with 🧠</span>
                </div>
              </div>
            </div>
          </div>

          {/* Bottom Bar */}
          <div className="pt-8 border-t border-[#27272a] flex flex-col md:flex-row justify-between items-center gap-4 text-xs font-medium text-[#71717a]">
            <div>© 2026 Satyapraman. All rights reserved.</div>
            <div className="flex items-center gap-4">
              <span>Designed & engineered by Team Claudes Plan</span>
              <span className="hidden md:inline">•</span>
              <a href="https://github.com/JatinWatwani/SIH26231-Satyapraman" target="_blank" rel="noreferrer" className="hover:text-white transition-colors">github.com/JatinWatwani/SIH26231-Satyapraman</a>
            </div>
          </div>
        </div>
      </footer>
      </div>

      {isTeamModalOpen && <TeamModal onClose={() => setIsTeamModalOpen(false)} />}
    </>
  );
}
