"use client";

import { X } from "lucide-react";

export default function TeamModal({ onClose }: { onClose: () => void }) {
  const team = [
    { name: "Archit Sali", role: "Tech Lead, AI & Backend", email: "architsali07@gmail.com", initials: "AS", color: "bg-blue-600" },
    { name: "Jatin Watwani", role: "ML/NLP", email: "jatin.naresh.watwani@gmail.com", initials: "JW", color: "bg-purple-600" },
    { name: "Pranav Dongardive", role: "Computer Vision & OCR", email: "pranavdongardive187@gmail.com", initials: "PD", color: "bg-magenta-600" },
    { name: "Pradnya Narawade", role: "QA & Compliance", email: "pradnyanardwep@gmail.com", initials: "PN", color: "bg-coral-600" },
    { name: "Karunnya Pachpole", role: "Mobile & Frontend", email: "karunnyapachpole6@gmail.com", initials: "KP", color: "bg-emerald-600" },
    { name: "Ajinkya Bhalerao", role: "Security & DevOps", email: "ajinkyabhalerao_comp@moderncoe.edu.in", initials: "AB", color: "bg-amber-600" }
  ];

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/40 dark:bg-slate-950/80 backdrop-blur-sm">
      <div className="bg-[#F5F5F0] dark:bg-slate-900 rounded-2xl w-full max-w-3xl overflow-hidden shadow-2xl relative animate-in fade-in zoom-in duration-200">
        <button 
          onClick={onClose}
          className="absolute top-4 right-4 text-slate-500 hover:text-slate-900 dark:hover:text-slate-100 transition-colors p-2 rounded-full hover:bg-slate-200 dark:hover:bg-slate-800"
        >
          <X size={24} />
        </button>
        
        <div className="p-8">
          <div className="mb-8">
            <span className="text-blue-600 font-bold text-xs tracking-widest uppercase">THE TEAM BEHIND SATYAPRAMAN</span>
            <h2 className="text-4xl font-extrabold text-slate-900 dark:text-white mt-2">Get in touch.</h2>
          </div>
          
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            {team.map((member, idx) => (
              <div key={idx} className="flex flex-col p-6 rounded-xl bg-white dark:bg-slate-800 shadow-sm border border-slate-200 dark:border-slate-700 hover:shadow-md transition-shadow text-center">
                <h3 className="font-bold text-lg text-slate-900 dark:text-white">{member.name}</h3>
                <p className="text-sm font-semibold text-slate-500 dark:text-slate-400 mt-1">{member.role}</p>
                <a href={`mailto:${member.email}`} className="text-sm text-blue-600 dark:text-blue-400 hover:underline mt-2">
                  {member.email}
                </a>
              </div>
            ))}
          </div>
        </div>
        
        <div className="bg-slate-100 dark:bg-slate-800 border-t border-slate-200 dark:border-slate-700 p-6 flex flex-col sm:flex-row items-center justify-between gap-4">
          <span className="text-slate-600 dark:text-slate-400 font-medium text-sm">Team Claudes Plan • Smart India Hackathon</span>
          <a href="https://github.com" target="_blank" rel="noreferrer" className="text-sm font-bold text-slate-900 dark:text-white hover:text-blue-600 dark:hover:text-blue-400 underline">
            View on GitHub
          </a>
        </div>
      </div>
    </div>
  );
}
