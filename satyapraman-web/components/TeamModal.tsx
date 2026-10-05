"use client";

import { X } from "lucide-react";

export default function TeamModal({ onClose }: { onClose: () => void }) {
  const team = [
    { name: "Archit Sali", role: "Tech Lead, AI & Backend", email: "architsali07@gmail.com", initials: "AS", color: "bg-[#3b82f6]" },
    { name: "Jatin Watwani", role: "ML/NLP", email: "jatin.naresh.watwani@gmail.com", initials: "JW", color: "bg-[#6366f1]" },
    { name: "Pranav Dongardive", role: "OCR", email: "pranavdongardive187@gmail.com", initials: "PD", color: "bg-[#a855f7]" },
    { name: "Pradnya Narawade", role: "QA & Compliance", email: "pradnyanardwep@gmail.com", initials: "PN", color: "bg-[#d946ef]" },
    { name: "Karunnya Pachpole", role: "Frontend", email: "karunnyapachpole6@gmail.com", initials: "KP", color: "bg-[#ec4899]" },
    { name: "Ajinkya Bhalerao", role: "DevOps & Testing", email: "ajinkyabhalerao_comp@moderncoe.edu.in", initials: "AB", color: "bg-[#f43f5e]" }
  ];

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/40 dark:bg-slate-950/80 backdrop-blur-sm">
      <div className="bg-[#F5F5F0] dark:bg-slate-900 rounded-2xl w-full max-w-3xl overflow-hidden shadow-2xl relative animate-in fade-in zoom-in duration-200">
        <button 
          onClick={onClose}
          className="absolute top-4 right-4 text-slate-500 hover:text-slate-900 dark:hover:text-slate-100 transition-colors p-2 rounded-xl hover:bg-slate-200 dark:hover:bg-slate-800 border border-slate-200"
        >
          <X size={20} strokeWidth={1.5} />
        </button>
        
        <div className="p-8">
          <div className="mb-8">
            <span className="text-blue-600 font-bold text-xs tracking-widest uppercase">THE TEAM BEHIND SATYAPRAMAN</span>
            <h2 className="text-4xl font-extrabold text-slate-900 dark:text-white mt-2">Get in touch.</h2>
          </div>
          
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {team.map((member, idx) => (
              <div key={idx} className="flex items-center gap-5 p-5 rounded-2xl bg-[#F2F1EC] dark:bg-slate-800 shadow-sm border border-[#E5E3D8] dark:border-slate-700 hover:shadow-md transition-shadow">
                <div className={`w-14 h-14 rounded-2xl flex items-center justify-center text-white font-black text-lg ${member.color}`}>
                  {member.initials}
                </div>
                <div className="flex flex-col">
                  <h3 className="font-bold text-[17px] text-slate-900 dark:text-white leading-tight mb-1">{member.name}</h3>
                  <a href={`mailto:${member.email}`} className="text-[13px] font-mono text-[#4F46E5] dark:text-blue-400 hover:underline">
                    {member.email.length > 30 ? member.email.substring(0, 27) + '...' : member.email}
                  </a>
                </div>
              </div>
            ))}
          </div>
        </div>
        
        <div className="bg-white dark:bg-slate-800 border-t border-slate-200 dark:border-slate-700 p-6 flex flex-col sm:flex-row items-center justify-between gap-4">
          <span className="text-slate-500 dark:text-slate-400 text-sm">Team Claudes Plan</span>
          <a href="https://github.com/JatinWatwani/SIH26231-Satyapraman" target="_blank" rel="noreferrer" className="text-sm font-bold text-[#4F46E5] dark:text-blue-400 flex items-center gap-1 hover:underline">
            View on GitHub &rarr;
          </a>
        </div>
      </div>
    </div>
  );
}
