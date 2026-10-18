"use client";

import React, { useState } from "react";
import { 
  X, Check, Copy, 
  Shield, FlaskConical, Link2, 
  Users, Cpu, Mail
} from "lucide-react";

export default function TeamModal({ onClose }: { onClose: () => void }) {
  const [activeTab, setActiveTab] = useState<"officers" | "engineers">("officers");
  const [copiedBadge, setCopiedBadge] = useState<string | null>(null);

  const handleCopy = (text: string) => {
    navigator.clipboard.writeText(text);
    setCopiedBadge(text);
    setTimeout(() => setCopiedBadge(null), 1800);
  };

  const officers = [
    {
      name: "Jatin Watwani",
      role: "Lead Systems Architect & AI Engineer",
      badge: "NCB-TECH-01",
      rank: "Tech Lead",
      status: "Active",
      dept: "Systems & Colorimetry ML",
      icon: Cpu,
      theme: {
        bg: "bg-amber-500/10",
        border: "border-amber-500/20",
        text: "text-amber-700",
        badgeBg: "bg-amber-50 text-amber-800 border-amber-200",
        avatarBg: "bg-gradient-to-br from-amber-500 to-orange-600",
      }
    },
    {
      name: "Superintendent A. Sharma",
      role: "Field Protocol & NDPS Compliance",
      badge: "NCB-OPS-402",
      rank: "Superintendent",
      status: "On Duty",
      dept: "Narcotics Enforcement Wing",
      icon: Shield,
      theme: {
        bg: "bg-emerald-500/10",
        border: "border-emerald-500/20",
        text: "text-emerald-700",
        badgeBg: "bg-emerald-50 text-emerald-800 border-emerald-200",
        avatarBg: "bg-gradient-to-br from-emerald-600 to-teal-700",
      }
    },
    {
      name: "Dr. K. Raman",
      role: "Chief Forensic Chemist (Spectroscopy)",
      badge: "CFSL-CH-19",
      rank: "Chief Chemist",
      status: "Active",
      dept: "Chemical Forensics Lab",
      icon: FlaskConical,
      theme: {
        bg: "bg-blue-500/10",
        border: "border-blue-500/20",
        text: "text-blue-700",
        badgeBg: "bg-blue-50 text-blue-800 border-blue-200",
        avatarBg: "bg-gradient-to-br from-blue-600 to-indigo-700",
      }
    },
    {
      name: "Inspector V. Singh",
      role: "Evidence Chain & Tamper Ledger",
      badge: "NCB-INV-88",
      rank: "Inspector",
      status: "Active",
      dept: "Chain of Custody Custodian",
      icon: Link2,
      theme: {
        bg: "bg-indigo-500/10",
        border: "border-indigo-500/20",
        text: "text-indigo-700",
        badgeBg: "bg-indigo-50 text-indigo-800 border-indigo-200",
        avatarBg: "bg-gradient-to-br from-indigo-600 to-violet-700",
      }
    }
  ];

  const engineers = [
    { name: "Archit Sali", role: "Tech Lead, AI & Backend", email: "architsali07@gmail.com", initials: "AS" },
    { name: "Jatin Watwani", role: "ML & Computer Vision", email: "jatin.naresh.watwani@gmail.com", initials: "JW" },
    { name: "Pranav Dongardive", role: "OCR & Document Intelligence", email: "pranavdongardive187@gmail.com", initials: "PD" },
    { name: "Pradnya Narawade", role: "QA & Compliance", email: "pradnyanardwep@gmail.com", initials: "PN" },
    { name: "Karunnya Pachpole", role: "Frontend & UI Engineering", email: "karunnyapachpole6@gmail.com", initials: "KP" },
    { name: "Ajinkya Bhalerao", role: "DevOps & Field Testing", email: "ajinkyabhalerao_comp@moderncoe.edu.in", initials: "AB" }
  ];

  return (
    <div 
      className="fixed inset-0 z-[100] flex items-center justify-center p-4 bg-slate-950/60 backdrop-blur-md animate-in fade-in duration-200"
      onClick={onClose}
    >
      <div 
        className="bg-white rounded-[2rem] w-full max-w-2xl overflow-hidden shadow-2xl border border-slate-200/90 relative flex flex-col max-h-[92vh] animate-in zoom-in-95 duration-200"
        onClick={(e) => e.stopPropagation()}
      >
        {/* Top Header - Bespoke & Crisp */}
        <div className="px-8 pt-7 pb-5 border-b border-slate-100 bg-gradient-to-b from-slate-50/80 to-white relative">
          <div className="flex items-start justify-between gap-4">
            <div className="flex items-center gap-3.5">
              <div className="w-11 h-11 rounded-2xl bg-amber-500/10 border border-amber-500/20 flex items-center justify-center flex-shrink-0 shadow-sm">
                <img 
                  src="/satyapraman_logo_transparent.png" 
                  alt="SatyaPraman" 
                  style={{ width: "auto", height: "auto" }}
                  className="w-7 h-7 object-contain max-h-7"
                />
              </div>
              <div>
                <h3 className="text-xl font-extrabold text-slate-900 tracking-tight">
                  SatyaPraman Forensic Unit
                </h3>
                <p className="text-xs text-slate-500 mt-0.5 font-medium">
                  Narcotics Control Bureau • Ministry of Home Affairs (MHA)
                </p>
              </div>
            </div>

            <button 
              onClick={onClose}
              className="w-8 h-8 rounded-full bg-slate-100 hover:bg-slate-200 text-slate-500 hover:text-slate-900 flex items-center justify-center transition-colors flex-shrink-0"
              title="Close dialog"
            >
              <X size={16} />
            </button>
          </div>

          {/* Segmented Tab Switcher */}
          <div className="mt-5 flex items-center bg-slate-100 p-1 rounded-xl w-fit border border-slate-200/60">
            <button
              onClick={() => setActiveTab("officers")}
              className={`px-3.5 py-1.5 rounded-lg text-xs font-bold transition-all flex items-center gap-2 ${
                activeTab === "officers"
                  ? "bg-white text-slate-900 shadow-sm"
                  : "text-slate-500 hover:text-slate-900"
              }`}
            >
              <Shield size={13} className={activeTab === "officers" ? "text-amber-600" : ""} />
              Core Operations Unit
            </button>
            <button
              onClick={() => setActiveTab("engineers")}
              className={`px-3.5 py-1.5 rounded-lg text-xs font-bold transition-all flex items-center gap-2 ${
                activeTab === "engineers"
                  ? "bg-white text-slate-900 shadow-sm"
                  : "text-slate-500 hover:text-slate-900"
              }`}
            >
              <Users size={13} className={activeTab === "engineers" ? "text-indigo-600" : ""} />
              Engineering Team
            </button>
          </div>
        </div>

        {/* Modal Body */}
        <div className="p-7 overflow-y-auto space-y-3 bg-[#fafbfc] flex-1">
          {activeTab === "officers" ? (
            <>
              {/* Personnel Cards */}
              <div className="space-y-2.5">
                {officers.map((officer, i) => {
                  const Icon = officer.icon;
                  return (
                    <div 
                      key={i} 
                      className="bg-white rounded-2xl p-4 border border-slate-200/80 shadow-[0_2px_6px_rgba(0,0,0,0.02)] hover:shadow-md hover:border-slate-300 transition-all flex items-center justify-between gap-4 group"
                    >
                      <div className="flex items-center gap-3.5 min-w-0">
                        {/* Custom Avatar with Role Icon */}
                        <div className={`w-11 h-11 rounded-xl ${officer.theme.avatarBg} text-white font-bold flex items-center justify-center text-xs shadow-sm flex-shrink-0 relative`}>
                          <span>{officer.name.split(' ').map(n => n[0]).slice(0, 2).join('')}</span>
                          <span className="absolute -bottom-1 -right-1 w-4 h-4 rounded-full bg-white shadow-sm flex items-center justify-center">
                            <Icon size={10} className={officer.theme.text} />
                          </span>
                        </div>

                        {/* Name & Role Hierarchy */}
                        <div className="min-w-0">
                          <div className="flex items-center gap-2">
                            <h4 className="text-[14px] font-bold text-slate-900 truncate">
                              {officer.name}
                            </h4>
                            <span className={`text-[10px] font-bold px-1.5 py-0.5 rounded-md border ${officer.theme.badgeBg}`}>
                              {officer.status}
                            </span>
                          </div>
                          <p className="text-xs text-slate-600 font-medium truncate mt-0.5">
                            {officer.role}
                          </p>
                          <p className="text-[11px] text-slate-400 font-mono mt-0.5">
                            {officer.dept}
                          </p>
                        </div>
                      </div>

                      {/* Monospace Badge Code */}
                      <button
                        onClick={() => handleCopy(officer.badge)}
                        className="flex items-center gap-1.5 px-2.5 py-1.5 rounded-xl bg-slate-50 hover:bg-slate-100 border border-slate-200/80 text-slate-600 hover:text-slate-900 transition-colors flex-shrink-0 group/btn"
                        title="Click to copy officer code"
                      >
                        <span className="font-mono text-xs font-bold tracking-tight">
                          {officer.badge}
                        </span>
                        {copiedBadge === officer.badge ? (
                          <Check size={12} className="text-emerald-600" />
                        ) : (
                          <Copy size={11} className="text-slate-400 group-hover/btn:text-slate-600" />
                        )}
                      </button>
                    </div>
                  );
                })}
              </div>
            </>
          ) : (
            /* Engineering Team */
            <div className="space-y-2.5">
              <div className="bg-slate-100 border border-slate-200/80 rounded-xl p-3 text-xs text-slate-700 flex items-center justify-between">
                <span className="font-semibold">Team Claudes Plan • Modern College of Engineering</span>
                <span className="font-mono text-[11px] text-slate-500 font-bold">Engineering</span>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                {engineers.map((eng, idx) => (
                  <div key={idx} className="bg-white rounded-xl p-3.5 border border-slate-200/80 shadow-sm flex items-start gap-3">
                    <div className="w-9 h-9 rounded-lg bg-indigo-600 text-white font-bold text-xs flex items-center justify-center flex-shrink-0">
                      {eng.initials}
                    </div>
                    <div className="min-w-0 flex-1">
                      <h4 className="font-bold text-xs text-slate-900 truncate">{eng.name}</h4>
                      <p className="text-[11px] text-slate-500 truncate">{eng.role}</p>
                      <button 
                        onClick={() => handleCopy(eng.email)}
                        className="text-[10px] font-mono text-indigo-600 hover:text-indigo-800 flex items-center gap-1 mt-1 truncate max-w-full"
                        title="Copy email"
                      >
                        <Mail size={10} className="flex-shrink-0" />
                        <span className="truncate">{eng.email}</span>
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>

        {/* Modal Footer */}
        <div className="px-8 py-4 bg-white border-t border-slate-100 flex items-center justify-between gap-4">
          <div className="flex items-center gap-2">
            <span className="w-2 h-2 rounded-full bg-emerald-500"></span>
            <span className="text-xs text-slate-500 font-mono">
              SatyaPraman v2.4
            </span>
          </div>

          <button
            onClick={onClose}
            className="px-5 py-2 rounded-xl bg-slate-900 hover:bg-black text-white text-xs font-bold transition-all shadow-sm active:scale-95"
          >
            Dismiss
          </button>
        </div>
      </div>
    </div>
  );
}
