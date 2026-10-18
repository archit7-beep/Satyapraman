"use client";

import Image from "next/image";
import Link from "next/link";
import { useState } from "react";
import { Download, GitBranch, ShieldCheck, Scale, ExternalLink } from "lucide-react";
import TeamModal from "./TeamModal";
import LegalModals, { LegalModalType } from "./LegalModals";

export default function Footer() {
  const [isTeamModalOpen, setIsTeamModalOpen] = useState(false);
  const [activeLegalModal, setActiveLegalModal] = useState<LegalModalType>(null);

  return (
    <>
      <footer className="w-full border-t border-slate-200/80 bg-white relative overflow-hidden font-sans">
        {/* Content Container */}
        <div className="w-full max-w-7xl mx-auto px-6 sm:px-10 lg:px-12 pt-14 pb-12 relative z-10">
          <div className="grid grid-cols-1 md:grid-cols-12 gap-10 md:gap-8 mb-12">
            {/* Left Brand Column */}
            <div className="md:col-span-5 flex flex-col items-start pr-0 md:pr-6">
              <div className="flex items-center gap-3 mb-3">
                <Link href="/dashboard" className="flex items-center flex-shrink-0 hover:scale-105 transition-transform" title="SatyaPraman Dashboard">
                  <Image
                    src="/satyapraman_logo_transparent.png"
                    alt="SatyaPraman"
                    width={32}
                    height={32}
                    style={{ width: "auto", height: "auto" }}
                    className="object-contain drop-shadow-sm max-h-8"
                  />
                </Link>
                <div className="flex items-center gap-2">
                  <Link href="/dashboard" className="text-[19px] font-bold text-slate-900 tracking-tight hover:text-indigo-600 transition-colors">
                    SatyaPraman
                  </Link>
                  <button
                    onClick={() => setActiveLegalModal("certificate")}
                    className="text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded-md bg-emerald-50 text-emerald-700 border border-emerald-200 hover:bg-emerald-100 transition-colors cursor-pointer"
                    title="View Section 63(4)(c) Certificate Standard"
                  >
                    BSA § 63(4)(c)
                  </button>
                </div>
              </div>

              <p className="text-xs text-slate-500 leading-relaxed max-w-sm mb-6 font-normal">
                Forensic chemical colorimetry & tamper-evident seizure dossier generator built for Indian law enforcement under Bharatiya Nagarik Suraksha Sanhita, 2023.
              </p>

              {/* Action Buttons */}
              <div className="flex flex-wrap items-center gap-3">
                <a
                  href="/satyapraman-release.apk"
                  download="Satyapraman-Field-v1.0.apk"
                  className="inline-flex items-center gap-2 px-3.5 py-2 rounded-xl bg-slate-900 hover:bg-black text-white text-xs font-semibold shadow-sm transition-all hover:scale-105 active:scale-95"
                >
                  <Download size={14} /> Android Field APK
                </a>
                <a
                  href="https://github.com/JatinWatwani/SIH26231-Satyapraman"
                  target="_blank"
                  rel="noreferrer"
                  className="inline-flex items-center gap-2 px-3.5 py-2 rounded-xl border border-slate-200 hover:bg-slate-50 text-slate-700 text-xs font-semibold transition-colors"
                >
                  <GitBranch size={14} /> Star on GitHub
                </a>
              </div>
            </div>

            {/* Navigation Columns (Forensic Modules, Legal & Standards, Project & Team) */}
            <div className="md:col-span-7 grid grid-cols-1 sm:grid-cols-3 gap-8">
              {/* Column 1: Forensic Modules */}
              <div className="flex flex-col">
                <div className="flex items-center gap-1.5 mb-4 text-slate-900">
                  <ShieldCheck size={14} className="text-slate-600" />
                  <h4 className="text-xs font-bold uppercase tracking-wider">
                    Forensic Modules
                  </h4>
                </div>
                <div className="flex flex-col gap-2.5 text-xs text-slate-500 font-medium">
                  <Link href="/dashboard" className="hover:text-slate-900 transition-colors">
                    Live Dashboard
                  </Link>
                  <Link href="/case-logs" className="hover:text-slate-900 transition-colors">
                    Seizure Case Logs
                  </Link>
                  <Link href="/test-kits" className="hover:text-slate-900 transition-colors">
                    Colorimetric Kits
                  </Link>
                  <button
                    onClick={() => setActiveLegalModal("dossier")}
                    className="text-left hover:text-slate-900 transition-colors"
                  >
                    Digital Dossiers
                  </button>
                </div>
              </div>

              {/* Column 2: Legal & Standards */}
              <div className="flex flex-col">
                <div className="flex items-center gap-1.5 mb-4 text-slate-900">
                  <Scale size={14} className="text-slate-600" />
                  <h4 className="text-xs font-bold uppercase tracking-wider">
                    Legal & Standards
                  </h4>
                </div>
                <div className="flex flex-col gap-2.5 text-xs text-slate-500 font-medium">
                  <button
                    onClick={() => setActiveLegalModal("bsa")}
                    className="text-left hover:text-slate-900 transition-colors"
                  >
                    BNSS / BSA 2023
                  </button>
                  <button
                    onClick={() => setActiveLegalModal("certificate")}
                    className="text-left hover:text-slate-900 transition-colors"
                  >
                    Section 63(4)(c) Certificate
                  </button>
                  <button
                    onClick={() => setActiveLegalModal("colorimetry")}
                    className="text-left hover:text-slate-900 transition-colors"
                  >
                    Kinetic Colorimetry Engine
                  </button>
                  <button
                    onClick={() => setActiveLegalModal("custody")}
                    className="text-left hover:text-slate-900 transition-colors"
                  >
                    Chain of Custody Protocol
                  </button>
                </div>
              </div>

              {/* Column 3: Project & Team */}
              <div className="flex flex-col">
                <div className="flex items-center gap-1.5 mb-4 text-slate-900">
                  <ExternalLink size={14} className="text-slate-600" />
                  <h4 className="text-xs font-bold uppercase tracking-wider">
                    Project & Team
                  </h4>
                </div>
                <div className="flex flex-col gap-2.5 text-xs text-slate-500 font-medium">
                  <button
                    onClick={() => setIsTeamModalOpen(true)}
                    className="text-left hover:text-slate-900 transition-colors"
                  >
                    Team Claudes Plan
                  </button>
                  <button
                    onClick={() => setIsTeamModalOpen(true)}
                    className="text-left hover:text-slate-900 transition-colors"
                  >
                    Contact Forensic Lead
                  </button>
                  <a
                    href="https://github.com/JatinWatwani/SIH26231-Satyapraman"
                    target="_blank"
                    rel="noreferrer"
                    className="hover:text-slate-900 transition-colors"
                  >
                    GitHub Repository
                  </a>
                  <button
                    onClick={() => setActiveLegalModal("sih")}
                    className="text-left hover:text-slate-900 transition-colors"
                  >
                    SIH Problem SIH26231
                  </button>
                </div>
              </div>
            </div>
          </div>

          {/* Divider */}
          <div className="border-t border-slate-100 my-6 w-full" />

          {/* Bottom Bar */}
          <div className="flex flex-col sm:flex-row items-center justify-between gap-4 text-xs font-normal">
            <div className="text-slate-400">
              © 2026 Satyapraman. Built by{" "}
              <button
                onClick={() => setIsTeamModalOpen(true)}
                className="text-slate-600 hover:text-slate-900 font-medium underline-offset-2 hover:underline"
              >
                Team Claudes Plan
              </button>{" "}
              for SIH26231.
            </div>
            <div className="flex items-center gap-4 text-slate-500 text-xs">
              <button
                onClick={() => setActiveLegalModal("certificate")}
                className="hover:text-slate-900 transition-colors"
              >
                BSA 2023 Section 63(4)(c) Compliant
              </button>
              <span>•</span>
              <button
                onClick={() => setActiveLegalModal("custody")}
                className="hover:text-slate-900 transition-colors"
              >
                Chain of Custody Standard
              </button>
              <span>•</span>
              <a
                href="https://github.com/JatinWatwani/SIH26231-Satyapraman"
                target="_blank"
                rel="noreferrer"
                className="hover:text-slate-900 transition-colors"
              >
                github.com/JatinWatwani/SIH26231-Satyapraman
              </a>
            </div>
          </div>
        </div>

        {/* Faded Giant Watermark spanning the base behind the bottom content */}
        <div
          className="absolute bottom-[-15px] sm:bottom-[-25px] md:bottom-[-35px] left-1/2 -translate-x-1/2 pointer-events-none select-none text-center font-black tracking-tighter text-slate-100 text-[100px] sm:text-[160px] md:text-[220px] lg:text-[270px] whitespace-nowrap leading-none z-0"
          style={{ letterSpacing: "-0.04em" }}
        >
          Satyapraman
        </div>
      </footer>

      {/* Interactive Modals */}
      <LegalModals
        activeModal={activeLegalModal}
        onClose={() => setActiveLegalModal(null)}
      />

      {isTeamModalOpen && <TeamModal onClose={() => setIsTeamModalOpen(false)} />}
    </>
  );
}
