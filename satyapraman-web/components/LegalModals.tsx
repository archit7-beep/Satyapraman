"use client";

import React from "react";
import { X, ShieldCheck, Scale, FileText, Cpu, Award, Download, ExternalLink, CheckCircle2 } from "lucide-react";
import Link from "next/link";

export type LegalModalType = "bsa" | "certificate" | "colorimetry" | "custody" | "sih" | "dossier" | null;

interface LegalModalsProps {
  activeModal: LegalModalType;
  onClose: () => void;
}

export default function LegalModals({ activeModal, onClose }: LegalModalsProps) {
  if (!activeModal) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/60 backdrop-blur-sm animate-fade-in">
      <div 
        className="bg-white rounded-3xl w-full max-w-2xl overflow-hidden shadow-2xl border border-slate-100 relative animate-scale-up max-h-[90vh] flex flex-col font-sans"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Header Bar */}
        <div className="p-6 border-b border-slate-100 flex items-center justify-between bg-slate-50/50">
          <div className="flex items-center gap-2.5">
            {activeModal === "certificate" && (
              <div className="w-8 h-8 rounded-full bg-emerald-100 text-emerald-700 flex items-center justify-center">
                <Award size={16} />
              </div>
            )}
            {activeModal === "bsa" && (
              <div className="w-8 h-8 rounded-full bg-indigo-100 text-indigo-700 flex items-center justify-center">
                <Scale size={16} />
              </div>
            )}
            {activeModal === "colorimetry" && (
              <div className="w-8 h-8 rounded-full bg-blue-100 text-blue-700 flex items-center justify-center">
                <Cpu size={16} />
              </div>
            )}
            {activeModal === "custody" && (
              <div className="w-8 h-8 rounded-full bg-amber-100 text-amber-700 flex items-center justify-center">
                <ShieldCheck size={16} />
              </div>
            )}
            {activeModal === "sih" && (
              <div className="w-8 h-8 rounded-full bg-purple-100 text-purple-700 flex items-center justify-center">
                <Award size={16} />
              </div>
            )}
            {activeModal === "dossier" && (
              <div className="w-8 h-8 rounded-full bg-slate-900 text-white flex items-center justify-center">
                <FileText size={16} />
              </div>
            )}
            <div>
              <span className="text-[10px] font-bold tracking-widest uppercase text-slate-400">
                Satyapraman Forensic Standard
              </span>
              <h3 className="text-base font-bold text-slate-900 leading-tight">
                {activeModal === "certificate" && "Section 63(4)(c) BSA Digital Certificate"}
                {activeModal === "bsa" && "Bharatiya Sakshya Adhiniyam, 2023 (BSA)"}
                {activeModal === "colorimetry" && "CIEDE2000 Spectrometry & Kinetic Math Engine"}
                {activeModal === "custody" && "Digital Chain of Custody Standard"}
                {activeModal === "sih" && "Smart India Hackathon • SIH26231"}
                {activeModal === "dossier" && "Section 63(4)(c) Seizure Dossier Generator"}
              </h3>
            </div>
          </div>

          <button
            onClick={onClose}
            className="w-8 h-8 rounded-full border border-slate-200 text-slate-400 hover:text-slate-700 hover:bg-slate-100 flex items-center justify-center transition-colors"
          >
            <X size={16} />
          </button>
        </div>

        {/* Modal Scrollable Content */}
        <div className="p-6 sm:p-8 overflow-y-auto space-y-6 text-sm text-slate-600 leading-relaxed">
          {/* 1. Section 63(4)(c) Certificate */}
          {activeModal === "certificate" && (
            <div className="space-y-5">
              <div className="p-4 bg-emerald-50/70 border border-emerald-200 rounded-2xl flex items-start gap-3">
                <CheckCircle2 size={18} className="text-emerald-600 flex-shrink-0 mt-0.5" />
                <p className="text-xs text-emerald-900 font-medium">
                  <strong>Statutory Digital Admissibility:</strong> This certificate guarantees full legal admissibility of field computer vision results in Indian courts under Section 63(4)(c) of the Bharatiya Sakshya Adhiniyam (BSA), 2023.
                </p>
              </div>

              <div className="p-5 bg-slate-50 rounded-2xl border border-slate-200/80 font-mono text-xs space-y-3">
                <div className="flex justify-between border-b border-slate-200 pb-2">
                  <span className="text-slate-400 uppercase">Issuing Authority:</span>
                  <span className="font-bold text-slate-800">Narcotics Control Bureau / State Police</span>
                </div>
                <div className="flex justify-between border-b border-slate-200 pb-2">
                  <span className="text-slate-400 uppercase">Statutory Clause:</span>
                  <span className="font-bold text-slate-800">Section 63(4)(c) BSA, 2023</span>
                </div>
                <div className="flex justify-between border-b border-slate-200 pb-2">
                  <span className="text-slate-400 uppercase">Integrity Hash:</span>
                  <span className="font-bold text-slate-800 truncate max-w-[280px]">
                    e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855
                  </span>
                </div>
                <div className="flex justify-between border-b border-slate-200 pb-2">
                  <span className="text-slate-400 uppercase">Time & Location:</span>
                  <span className="font-bold text-slate-800">GPS Timestamped & Geo-Locked</span>
                </div>
                <div className="flex justify-between pt-1">
                  <span className="text-slate-400 uppercase">Evidence Status:</span>
                  <span className="font-bold text-emerald-600">TAMPER-EVIDENT VERIFIED</span>
                </div>
              </div>

              <p className="text-xs text-slate-500">
                Any scan logged through the Satyapraman Android field APK automatically compiles a cryptographic certificate bundle embeddable into courtroom evidence dossiers.
              </p>

              <div className="flex items-center gap-3 pt-2">
                <Link
                  href="/case-logs"
                  onClick={onClose}
                  className="px-5 py-2.5 bg-slate-900 hover:bg-black text-white rounded-xl text-xs font-semibold shadow-sm transition-all"
                >
                  View Active Case Dossiers
                </Link>
                <button
                  onClick={onClose}
                  className="px-5 py-2.5 border border-slate-200 hover:bg-slate-50 text-slate-700 rounded-xl text-xs font-semibold transition-colors"
                >
                  Dismiss
                </button>
              </div>
            </div>
          )}

          {/* 2. BSA 2023 Framework */}
          {activeModal === "bsa" && (
            <div className="space-y-4">
              <p>
                The <strong>Bharatiya Sakshya Adhiniyam, 2023 (BSA)</strong> came into effect on <strong>1st July 2024</strong>, replacing the colonial Indian Evidence Act of 1872. It establishes modern legal provisions for electronic evidence.
              </p>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-2">
                <div className="p-4 bg-slate-50 rounded-2xl border border-slate-200">
                  <span className="text-xs font-bold text-slate-900 block mb-1">Section 63 BSA</span>
                  <p className="text-xs text-slate-500">
                    Governs electronic records admissibility, removing the need for original device hardware presentation when verified by automated cryptographic certificates.
                  </p>
                </div>
                <div className="p-4 bg-slate-50 rounded-2xl border border-slate-200">
                  <span className="text-xs font-bold text-slate-900 block mb-1">Section 105 BNSS</span>
                  <p className="text-xs text-slate-500">
                    Mandates video/audio recording of search and seizure operations, establishing a digital chain of custody from field collection.
                  </p>
                </div>
              </div>

              <p className="text-xs text-slate-500 pt-2">
                Satyapraman complies strictly with both statutes by combining real-time camera capture, ArUco color correction, and tamper-evident PDF compilation.
              </p>

              <div className="flex items-center gap-3 pt-2">
                <Link
                  href="/test-kits"
                  onClick={onClose}
                  className="px-5 py-2.5 bg-slate-900 hover:bg-black text-white rounded-xl text-xs font-semibold shadow-sm transition-all"
                >
                  Inspect Test Matrix
                </Link>
                <button
                  onClick={onClose}
                  className="px-5 py-2.5 border border-slate-200 hover:bg-slate-50 text-slate-700 rounded-xl text-xs font-semibold transition-colors"
                >
                  Close
                </button>
              </div>
            </div>
          )}

          {/* 3. Colorimetry Engine */}
          {activeModal === "colorimetry" && (
            <div className="space-y-4">
              <p>
                The Satyapraman <strong>Kinetic Colorimetry Engine</strong> computes high-precision chemical color transitions across the <strong>CIE L*a*b*</strong> perceptual color space.
              </p>

              <div className="space-y-3 pt-1">
                <div className="p-3.5 bg-slate-50 rounded-xl border border-slate-200 text-xs">
                  <strong className="text-slate-800">1. CIEDE2000 Distance (ΔE):</strong> Measures chromatic deviation matching human perception and accounting for lightness, chroma, and hue non-uniformities.
                </div>
                <div className="p-3.5 bg-slate-50 rounded-xl border border-slate-200 text-xs">
                  <strong className="text-slate-800">2. ArUco Reference Card:</strong> Normalizes ambient lighting conditions (compensating for direct sunlight, sodium vapor street lamps, and shadow variations).
                </div>
                <div className="p-3.5 bg-slate-50 rounded-xl border border-slate-200 text-xs">
                  <strong className="text-slate-800">3. Multi-Reagent Stage Kinetics:</strong> Analyzes sequential chemical ampoule reactions (e.g. Marquis, Mecke, Scott) over the reaction window.
                </div>
              </div>

              <div className="flex items-center gap-3 pt-3">
                <Link
                  href="/test-kits"
                  onClick={onClose}
                  className="px-5 py-2.5 bg-slate-900 hover:bg-black text-white rounded-xl text-xs font-semibold shadow-sm transition-all"
                >
                  View NARK® II & NIK Charts
                </Link>
                <button
                  onClick={onClose}
                  className="px-5 py-2.5 border border-slate-200 hover:bg-slate-50 text-slate-700 rounded-xl text-xs font-semibold transition-colors"
                >
                  Close
                </button>
              </div>
            </div>
          )}

          {/* 4. Chain of Custody */}
          {activeModal === "custody" && (
            <div className="space-y-4">
              <p>
                To satisfy the strict standards of Section 63(4)(c) BSA, Satyapraman records an unbroken, cryptographically verified chain of custody:
              </p>

              <div className="space-y-2.5 pt-1">
                <div className="flex items-center gap-3 p-3 bg-slate-50 rounded-xl border border-slate-200 text-xs">
                  <span className="w-5 h-5 rounded-full bg-slate-900 text-white flex items-center justify-center font-bold text-[10px]">1</span>
                  <span><strong>Field Capture:</strong> Operator ID, exact GPS coordinates, and device timestamp recorded.</span>
                </div>
                <div className="flex items-center gap-3 p-3 bg-slate-50 rounded-xl border border-slate-200 text-xs">
                  <span className="w-5 h-5 rounded-full bg-slate-900 text-white flex items-center justify-center font-bold text-[10px]">2</span>
                  <span><strong>Spectrometric Evaluation:</strong> CIEDE2000 color delta and confidence rating computed.</span>
                </div>
                <div className="flex items-center gap-3 p-3 bg-slate-50 rounded-xl border border-slate-200 text-xs">
                  <span className="w-5 h-5 rounded-full bg-slate-900 text-white flex items-center justify-center font-bold text-[10px]">3</span>
                  <span><strong>SHA-256 Digest:</strong> Cryptographic hash created across raw video, coordinates, and report parameters.</span>
                </div>
                <div className="flex items-center gap-3 p-3 bg-slate-50 rounded-xl border border-slate-200 text-xs">
                  <span className="w-5 h-5 rounded-full bg-slate-900 text-white flex items-center justify-center font-bold text-[10px]">4</span>
                  <span><strong>Immutable Dossier:</strong> Digitally signed PDF dossier compiled and synced to central registry.</span>
                </div>
              </div>

              <div className="flex items-center gap-3 pt-3">
                <Link
                  href="/case-logs"
                  onClick={onClose}
                  className="px-5 py-2.5 bg-slate-900 hover:bg-black text-white rounded-xl text-xs font-semibold shadow-sm transition-all"
                >
                  Inspect Case Registry
                </Link>
                <button
                  onClick={onClose}
                  className="px-5 py-2.5 border border-slate-200 hover:bg-slate-50 text-slate-700 rounded-xl text-xs font-semibold transition-colors"
                >
                  Close
                </button>
              </div>
            </div>
          )}

          {/* 5. SIH Problem Statement */}
          {activeModal === "sih" && (
            <div className="space-y-4">
              <div className="p-4 bg-purple-50 border border-purple-200 rounded-2xl">
                <span className="text-[10px] font-black uppercase text-purple-700 tracking-wider">SIH 2024 Problem Code</span>
                <h4 className="text-base font-black text-purple-900 mt-0.5">SIH26231</h4>
                <p className="text-xs text-purple-800 font-medium mt-1">
                  <strong>Domain:</strong> Ministry of Home Affairs (MHA) / Narcotics Control Bureau (NCB)
                </p>
              </div>

              <p className="text-xs leading-relaxed text-slate-600">
                <strong>Problem Title:</strong> Mobile & Edge-based AI Application for Rapid Presumptive Colorimetric Testing of Narcotics and Psychotropic Substances with Section 63(4)(c) BSA Evidentiary Verification.
              </p>

              <div className="p-4 bg-slate-50 rounded-2xl border border-slate-200 text-xs space-y-1.5">
                <p><strong>Developed By:</strong> Team Claudes Plan</p>
                <p><strong>Lead Platform:</strong> Satyapraman Field Suite (Android + Web Dashboard)</p>
                <p><strong>Source Repository:</strong> JatinWatwani/SIH26231-Satyapraman</p>
              </div>

              <div className="flex items-center gap-3 pt-2">
                <a
                  href="https://github.com/JatinWatwani/SIH26231-Satyapraman"
                  target="_blank"
                  rel="noreferrer"
                  className="inline-flex items-center gap-2 px-5 py-2.5 bg-slate-900 hover:bg-black text-white rounded-xl text-xs font-semibold shadow-sm transition-all"
                >
                  <ExternalLink size={14} /> Open GitHub Project
                </a>
                <button
                  onClick={onClose}
                  className="px-5 py-2.5 border border-slate-200 hover:bg-slate-50 text-slate-700 rounded-xl text-xs font-semibold transition-colors"
                >
                  Close
                </button>
              </div>
            </div>
          )}

          {/* 6. Digital Dossiers */}
          {activeModal === "dossier" && (
            <div className="space-y-4">
              <p>
                Satyapraman automatically compiles tamper-evident PDF dossiers containing Section 65B/63(4)(c) certificates, reagent reaction curves, and photographic evidence.
              </p>

              <div className="p-5 bg-slate-50 rounded-2xl border border-slate-200 text-xs space-y-2">
                <div className="flex items-center justify-between font-bold text-slate-800">
                  <span>Standard Dossier Includes:</span>
                  <span className="text-emerald-600">BSA Compliant</span>
                </div>
                <ul className="list-disc list-inside space-y-1 text-slate-500 pl-1">
                  <li>High-resolution optical reaction images and ArUco calibration points</li>
                  <li>Measured CIE L*a*b* coordinates and ΔE spectral deviation</li>
                  <li>Officer badge ID, police station jurisdiction, and verified GPS coordinates</li>
                  <li>Cryptographic SHA-256 seal guaranteeing immutability</li>
                </ul>
              </div>

              <div className="flex items-center gap-3 pt-2">
                <Link
                  href="/case-logs"
                  onClick={onClose}
                  className="px-5 py-2.5 bg-slate-900 hover:bg-black text-white rounded-xl text-xs font-semibold shadow-sm transition-all"
                >
                  Browse Case Logs & Download PDFs
                </Link>
                <button
                  onClick={onClose}
                  className="px-5 py-2.5 border border-slate-200 hover:bg-slate-50 text-slate-700 rounded-xl text-xs font-semibold transition-colors"
                >
                  Close
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
