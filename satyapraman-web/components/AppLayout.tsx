"use client";

import React, { useState, useEffect } from "react";
import { supabase } from "@/lib/supabase";
import { 
  Bell, ShieldCheck, Check, Copy,
  X, ChevronRight, Users, ChevronDown,
  Shield, FileText, CheckCircle2
} from "lucide-react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import Footer from "./Footer";
import TeamModal from "./TeamModal";

type AlertItem = {
  id: string | number;
  caseId?: string;
  title: string;
  subtitle: string;
  timeStr: string;
  category: 'all' | 'mentions' | 'system';
  isDarkIcon?: boolean;
};

export default function AppLayout({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();
  
  let activeTab = 'Dashboard';
  if (pathname) {
    if (pathname.includes('/case-logs')) activeTab = 'Case Logs';
    else if (pathname.includes('/test-kits')) activeTab = 'Test Kits';
    else if (pathname.includes('/analytics')) activeTab = 'Analytics';
  }

  const [notificationMsg, setNotificationMsg] = useState<string | null>(null);
  const [hasUnread, setHasUnread] = useState(true);
  const [isNotifOpen, setIsNotifOpen] = useState(false);
  const [isProfileOpen, setIsProfileOpen] = useState(false);
  const [isTeamModalOpen, setIsTeamModalOpen] = useState(false);
  const [copiedEmail, setCopiedEmail] = useState(false);
  const [notifTab, setNotifTab] = useState<'All' | 'Mentions' | 'System'>('All');
  const [isNotifMenuOpen, setIsNotifMenuOpen] = useState(false);

  const [notificationsList, setNotificationsList] = useState<AlertItem[]>([
    {
      id: "alert-1",
      caseId: "897e7e9b",
      title: "Case 897E7E9B",
      subtitle: "Logged by Atharva Koranne",
      timeStr: "17:16",
      category: "all",
      isDarkIcon: false,
    },
    {
      id: "alert-2",
      caseId: "6b40b6b1",
      title: "Case 6B40B6B1",
      subtitle: "Logged by Atharva Koranne",
      timeStr: "11:19",
      category: "mentions",
      isDarkIcon: false,
    },
    {
      id: "alert-3",
      caseId: "a649ac67",
      title: "Case A649AC67",
      subtitle: "Logged by Atharva Koranne",
      timeStr: "02:06",
      category: "mentions",
      isDarkIcon: false,
    },
    {
      id: "alert-4",
      caseId: "3a51585d",
      title: "Case 3A51585D",
      subtitle: "Chain of Custody Ledger Seal",
      timeStr: "09:30",
      category: "system",
      isDarkIcon: true,
    }
  ]);

  const navLinks = [
    { name: 'Dashboard', href: '/dashboard' },
    { name: 'Case Logs', href: '/case-logs' },
    { name: 'Test Kits', href: '/test-kits' },
  ];

  useEffect(() => {
    // Fetch recent scans from Supabase to augment the notification list
    const fetchRecentScans = async () => {
      const { data } = await supabase
        .from('scans')
        .select('id, created_at, operator_id, presumptive_result')
        .order('created_at', { ascending: false })
        .limit(6);
        
      if (data && data.length > 0) {
        const fetchedAlerts: AlertItem[] = data.map((scan, idx) => ({
          id: scan.id,
          caseId: scan.id,
          title: `Case ${scan.id.split('-')[0].toUpperCase()}`,
          subtitle: `Logged by ${(!scan.operator_id || scan.operator_id.includes('OFFICER-01') || scan.operator_id.includes('NCB')) ? 'Atharva Koranne' : scan.operator_id.trim()}`,
          timeStr: new Date(scan.created_at).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
          category: idx % 2 === 0 ? "all" : (idx === 1 ? "mentions" : "system"),
          isDarkIcon: idx === 0,
        }));
        setNotificationsList(fetchedAlerts);
      }
    };
    
    fetchRecentScans();

    // Subscribe to new scans in real-time
    const subscription = supabase
      .channel('public:scans:layout')
      .on('postgres_changes', { event: 'INSERT', schema: 'public', table: 'scans' }, (payload) => {
        const scan = payload.new;
        setNotificationMsg(`Case ${scan.id?.split('-')[0]?.toUpperCase()} was securely logged.`);
        setHasUnread(true);
        setNotificationsList(prev => [{
          id: scan.id || Date.now(),
          caseId: scan.id,
          title: `Case ${scan.id?.split('-')[0]?.toUpperCase()}`,
          subtitle: `Logged by ${(!scan.operator_id || scan.operator_id.includes('OFFICER-01') || scan.operator_id.includes('NCB')) ? 'Atharva Koranne' : scan.operator_id.trim()}`,
          timeStr: new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
          category: "all",
          isDarkIcon: false,
        }, ...prev]);
        setTimeout(() => setNotificationMsg(null), 5000);
      })
      .subscribe();

    return () => {
      supabase.removeChannel(subscription);
    };
  }, []);

  const handleCopyEmail = () => {
    navigator.clipboard.writeText("officer.ncb@gov.in");
    setCopiedEmail(true);
    setTimeout(() => setCopiedEmail(false), 2000);
  };

  // Filter alerts by active tab
  const filteredAlerts = notificationsList.filter(item => {
    if (notifTab === 'All') return true;
    if (notifTab === 'Mentions') return item.category === 'mentions' || item.title.toLowerCase().includes('mention');
    if (notifTab === 'System') return item.category === 'system' || item.title.toLowerCase().includes('system');
    return true;
  });

  return (
    <div className="bg-[#f4f7f9] text-slate-900 font-sans h-screen w-screen overflow-hidden flex flex-col selection:bg-indigo-500 selection:text-white relative">
      <style dangerouslySetInnerHTML={{__html: `
        @keyframes shineSweep {
          0% { transform: translateX(-150%) skewX(-20deg); }
          100% { transform: translateX(250%) skewX(-20deg); }
        }
        .animate-shine-hover:hover .shine-effect {
          animation: shineSweep 1.1s ease-in-out infinite;
        }

        @keyframes modalFadeIn {
          0% { opacity: 0; transform: scale(0.97) translateY(8px); }
          100% { opacity: 1; transform: scale(1) translateY(0); }
        }
        .animate-modal-pop {
          animation: modalFadeIn 0.2s cubic-bezier(0.16, 1, 0.3, 1) forwards;
        }
      `}} />

      {/* Main App Container */}
      <div className="w-full h-full max-w-[2400px] mx-auto overflow-hidden flex flex-col relative">
        
        {/* Transparent Header: Just Individual Buttons with Generous Spacing */}
        <header className="w-full flex items-center justify-between px-8 md:px-14 py-5 z-40 bg-transparent flex-shrink-0">
          
          {/* Left: Logo Button */}
          <Link 
            href="/dashboard"
            className="flex items-center gap-3 group transition-transform duration-200 hover:scale-105 active:scale-95"
            title="Satyapraman Dashboard"
          >
            <img 
              src="/satyapraman_logo_transparent.png" 
              alt="Satyapraman" 
              className="w-9 h-9 object-contain drop-shadow-sm group-hover:rotate-6 transition-transform duration-300" 
            />
            <span className="text-xl font-bold tracking-tight text-slate-800">SatyaPraman</span>
          </Link>

          {/* Middle: Transparent Individual Nav Buttons with Generous Spacing */}
          <nav className="hidden md:flex items-center gap-10 lg:gap-14 text-sm font-semibold">
            {navLinks.map(link => {
              const isActive = activeTab === link.name;

              return (
                <Link 
                  key={link.name} 
                  href={link.href} 
                  className={`relative py-1.5 px-2 transition-all duration-200 transform hover:scale-105 active:scale-95 ${
                    isActive 
                      ? 'text-slate-950 font-bold' 
                      : 'text-slate-500 hover:text-slate-950'
                  }`}
                >
                  <span>{link.name}</span>
                  {isActive && (
                    <span className="absolute -bottom-1 left-2 right-2 h-0.5 bg-slate-950 rounded-full" />
                  )}
                </Link>
              );
            })}

            {/* Individual Team Button */}
            <button
              onClick={() => setIsTeamModalOpen(true)}
              className="relative py-1.5 px-2 transition-all duration-200 transform hover:scale-105 active:scale-95 text-slate-500 hover:text-slate-950 font-semibold"
            >
              Team
            </button>
          </nav>

          {/* Right: Officer Action Pill + Notification Bell on Far Right */}
          <div className="flex items-center gap-3">

            {/* Individual Action Pill Button (Account) */}
            <div className="relative">
              <button 
                onClick={() => {
                  setIsProfileOpen(!isProfileOpen);
                  setIsNotifOpen(false);
                }}
                className="group relative overflow-hidden font-medium px-5 py-2.5 rounded-full text-xs sm:text-sm transition-all duration-300 hover:scale-[1.03] active:scale-[0.97] shadow-md flex items-center gap-2 bg-[#111215] hover:bg-[#1f2126] text-white animate-shine-hover"
                title="NCB Officer Account & Dispatch console"
              >
                {/* Diagonal Sheen Shimmer Effect on hover */}
                <span className="shine-effect absolute top-0 -left-[100%] w-1/2 h-full bg-gradient-to-r from-transparent via-white/25 to-transparent skew-x-[-20deg] pointer-events-none" />

                <span className="font-mono text-xs font-bold tracking-tight">officer.ncb@gov.in</span>
                <span className="w-1.5 h-1.5 rounded-full bg-emerald-400" />
              </button>

              {/* Profile & Dispatch Console Dropdown */}
              {isProfileOpen && (
                <div className="absolute right-0 mt-3 w-72 bg-white rounded-2xl shadow-xl border border-slate-100 py-2.5 z-50 animate-modal-pop text-slate-800">
                  <div className="px-4 py-2 border-b border-slate-100">
                    <div className="flex items-center justify-between">
                      <p className="text-xs font-bold text-slate-900 flex items-center gap-1.5">
                        <ShieldCheck size={14} className="text-emerald-600" /> Narcotics Control Bureau
                      </p>
                    </div>
                    <p className="text-[11px] text-slate-500 mt-1">Superintendent Field Officer (Zone 4)</p>
                  </div>

                  {/* Copy Email Button */}
                  <div className="px-3 pt-2 pb-1">
                    <button 
                      onClick={handleCopyEmail}
                      className="w-full flex items-center justify-between px-3 py-2 bg-slate-50 hover:bg-indigo-50/60 text-slate-700 hover:text-indigo-600 rounded-xl transition-all duration-200 text-xs font-mono"
                    >
                      <span className="truncate">officer.ncb@gov.in</span>
                      <span className="flex items-center gap-1 text-[11px] font-sans font-semibold text-indigo-600 flex-shrink-0">
                        {copiedEmail ? <Check size={12} className="text-emerald-600" /> : <Copy size={12} />}
                        {copiedEmail ? "Copied!" : "Copy"}
                      </span>
                    </button>
                  </div>

                  {/* Quick Action Links */}
                  <div className="px-2 pt-1 pb-1">
                    <Link
                      href="/case-logs"
                      onClick={() => setIsProfileOpen(false)}
                      className="w-full text-left px-3 py-1.5 text-xs font-medium text-slate-700 hover:text-indigo-600 hover:bg-slate-50 rounded-lg transition-colors flex items-center gap-2"
                    >
                      <span>📋</span> Seizure Registry Logs
                    </Link>
                    <Link
                      href="/test-kits"
                      onClick={() => setIsProfileOpen(false)}
                      className="w-full text-left px-3 py-1.5 text-xs font-medium text-slate-700 hover:text-indigo-600 hover:bg-slate-50 rounded-lg transition-colors flex items-center gap-2"
                    >
                      <span>🧪</span> Reagent Chemical Matrix
                    </Link>
                    <button
                      onClick={() => {
                        setIsProfileOpen(false);
                        setIsTeamModalOpen(true);
                      }}
                      className="w-full text-left px-3 py-1.5 text-xs font-medium text-slate-700 hover:text-indigo-600 hover:bg-slate-50 rounded-lg transition-colors flex items-center gap-2"
                    >
                      <span>👥</span> Team Claudes Plan (Developers)
                    </button>
                  </div>

                  <div className="border-t border-slate-100 px-2 pt-1">
                    <button 
                      onClick={() => {
                        sessionStorage.removeItem("satyapraman_auth");
                        window.location.href = "/";
                      }}
                      className="w-full text-left px-3 py-2 text-xs font-bold text-red-600 hover:bg-red-50 rounded-lg transition-colors flex items-center justify-between"
                    >
                      <span className="flex items-center gap-2">
                        <span className="w-1.5 h-1.5 rounded-full bg-red-500"></span> Sign Out
                      </span>
                      <span className="text-[10px] text-red-400">Lock Session</span>
                    </button>
                  </div>
                </div>
              )}
            </div>
            
            {/* Notification Bell Button (Rightmost, Perfect Placement) */}
            <div className="relative">
              <button 
                onClick={() => {
                  setIsNotifOpen(!isNotifOpen);
                  setIsProfileOpen(false);
                  setHasUnread(false);
                }}
                className="relative p-2 rounded-full transition-transform duration-200 hover:scale-110 active:scale-95 flex items-center justify-center text-slate-900"
                title="Notifications"
              >
                {/* Solid Black Bell Icon */}
                <Bell size={22} className="fill-slate-900 text-slate-900" />
                
                {/* Red Circular Badge with Counter */}
                {notificationsList.length > 0 && (
                  <span className="absolute top-0.5 right-0.5 min-w-[18px] h-[18px] px-1 rounded-full bg-[#ef4444] text-[11px] font-bold text-white flex items-center justify-center shadow-sm">
                    {notificationsList.length > 9 ? '9+' : notificationsList.length}
                  </span>
                )}
              </button>

              {/* Notification Popover with Component-Level Fillet Curves */}
              {isNotifOpen && (
                <div className="absolute right-0 mt-3 w-[340px] bg-white rounded-3xl shadow-[0_22px_60px_-15px_rgba(0,0,0,0.22)] border border-slate-200/80 overflow-hidden z-[70] animate-modal-pop text-slate-800">
                  
                  {/* Tabbed Header Container with Grey Background */}
                  <div className="relative h-12 bg-[#eaecf0] select-none rounded-t-3xl flex items-stretch">
                    
                    {/* Tab 1: All */}
                    <div className="relative flex">
                      <button
                        onClick={() => setNotifTab('All')}
                        className={`relative z-10 px-6 pt-3 pb-2 flex flex-col items-center justify-center transition-all ${
                          notifTab === 'All'
                            ? 'bg-white text-slate-950 font-bold rounded-tl-3xl rounded-tr-2xl'
                            : 'bg-transparent text-slate-700 hover:text-slate-950 font-semibold'
                        }`}
                      >
                        <span className="text-[14px] font-bold tracking-tight">All</span>
                        {notifTab === 'All' && (
                          <span className="w-8 h-[3px] bg-black rounded-full mt-1" />
                        )}

                        {/* Inverted Fillet Curve on Right of Active Tab */}
                        {notifTab === 'All' && (
                          <svg className="absolute bottom-0 -right-4 w-4 h-4 pointer-events-none" viewBox="0 0 16 16" fill="none">
                            <path d="M 0 0 C 0 8 8 16 16 16 L 0 16 Z" fill="#ffffff" />
                          </svg>
                        )}
                      </button>
                    </div>

                    {/* Tab 2: Mentions */}
                    <div className="relative flex">
                      <button
                        onClick={() => setNotifTab('Mentions')}
                        className={`relative z-10 px-5 pt-3 pb-2 flex flex-col items-center justify-center transition-all ${
                          notifTab === 'Mentions'
                            ? 'bg-white text-slate-950 font-bold rounded-t-2xl'
                            : 'bg-transparent text-slate-700 hover:text-slate-950 font-semibold'
                        }`}
                      >
                        <span className="text-[13px] tracking-tight">Mentions</span>
                        {notifTab === 'Mentions' && (
                          <span className="w-8 h-[3px] bg-black rounded-full mt-1" />
                        )}

                        {/* Inverted Fillet Curve on Left */}
                        {notifTab === 'Mentions' && (
                          <svg className="absolute bottom-0 -left-4 w-4 h-4 pointer-events-none" viewBox="0 0 16 16" fill="none">
                            <path d="M 0 16 C 8 16 16 8 16 0 L 16 16 Z" fill="#ffffff" />
                          </svg>
                        )}

                        {/* Inverted Fillet Curve on Right */}
                        {notifTab === 'Mentions' && (
                          <svg className="absolute bottom-0 -right-4 w-4 h-4 pointer-events-none" viewBox="0 0 16 16" fill="none">
                            <path d="M 0 0 C 0 8 8 16 16 16 L 0 16 Z" fill="#ffffff" />
                          </svg>
                        )}
                      </button>
                    </div>

                    {/* Tab 3: System */}
                    <div className="relative flex">
                      <button
                        onClick={() => setNotifTab('System')}
                        className={`relative z-10 px-5 pt-3 pb-2 flex flex-col items-center justify-center transition-all ${
                          notifTab === 'System'
                            ? 'bg-white text-slate-950 font-bold rounded-t-2xl'
                            : 'bg-transparent text-slate-700 hover:text-slate-950 font-semibold'
                        }`}
                      >
                        <span className="text-[13px] tracking-tight">System</span>
                        {notifTab === 'System' && (
                          <span className="w-8 h-[3px] bg-black rounded-full mt-1" />
                        )}

                        {/* Inverted Fillet Curve on Left */}
                        {notifTab === 'System' && (
                          <svg className="absolute bottom-0 -left-4 w-4 h-4 pointer-events-none" viewBox="0 0 16 16" fill="none">
                            <path d="M 0 16 C 8 16 16 8 16 0 L 16 16 Z" fill="#ffffff" />
                          </svg>
                        )}

                        {/* Inverted Fillet Curve on Right */}
                        {notifTab === 'System' && (
                          <svg className="absolute bottom-0 -right-4 w-4 h-4 pointer-events-none" viewBox="0 0 16 16" fill="none">
                            <path d="M 0 0 C 0 8 8 16 16 16 L 0 16 Z" fill="#ffffff" />
                          </svg>
                        )}
                      </button>
                    </div>

                    {/* Dropdown Chevron Action */}
                    <div className="flex-1 flex items-center justify-end pr-3.5">
                      <div className="relative">
                        <button
                          onClick={() => setIsNotifMenuOpen(!isNotifMenuOpen)}
                          className="p-1.5 rounded-lg text-slate-600 hover:text-slate-950 hover:bg-slate-300/40 transition-colors"
                          title="Options"
                        >
                          <ChevronDown size={15} strokeWidth={2.4} />
                        </button>

                        {isNotifMenuOpen && (
                          <div className="absolute right-0 mt-2 w-36 bg-white rounded-xl shadow-xl border border-slate-100 py-1 z-50 text-xs">
                            <button
                              onClick={() => {
                                setNotificationsList([
                                  {
                                    id: "alert-1",
                                    caseId: "897e7e9b",
                                    title: "Case 897E7E9B",
                                    subtitle: "Logged by Atharva Koranne",
                                    timeStr: "17:16",
                                    category: "all",
                                    isDarkIcon: false,
                                  },
                                  {
                                    id: "alert-2",
                                    caseId: "6b40b6b1",
                                    title: "Case 6B40B6B1",
                                    subtitle: "Logged by Atharva Koranne",
                                    timeStr: "11:19",
                                    category: "mentions",
                                    isDarkIcon: false,
                                  },
                                  {
                                    id: "alert-3",
                                    caseId: "a649ac67",
                                    title: "Case A649AC67",
                                    subtitle: "Logged by Atharva Koranne",
                                    timeStr: "02:06",
                                    category: "mentions",
                                    isDarkIcon: false,
                                  },
                                  {
                                    id: "alert-4",
                                    caseId: "3a51585d",
                                    title: "Case 3A51585D",
                                    subtitle: "Chain of Custody Ledger Seal",
                                    timeStr: "09:30",
                                    category: "system",
                                    isDarkIcon: true,
                                  }
                                ]);
                                setIsNotifMenuOpen(false);
                              }}
                              className="w-full text-left px-3 py-1.5 hover:bg-slate-50 text-slate-700 font-medium"
                            >
                              Reset alerts
                            </button>
                            <button
                              onClick={() => {
                                setNotificationsList([]);
                                setIsNotifMenuOpen(false);
                              }}
                              className="w-full text-left px-3 py-1.5 hover:bg-slate-50 text-red-600 font-medium"
                            >
                              Clear all
                            </button>
                          </div>
                        )}
                      </div>
                    </div>
                  </div>

                  {/* Body Content: 100% White, Seamlessly Connected to Active Tab */}
                  <div className="bg-white divide-y divide-slate-100 max-h-[340px] overflow-y-auto">
                    {filteredAlerts.length === 0 ? (
                      <div className="py-12 text-center text-slate-400 text-xs space-y-1">
                        <CheckCircle2 size={22} className="mx-auto text-slate-300" />
                        <p className="font-semibold text-slate-600 mt-2">No notifications in {notifTab}</p>
                        <p className="text-[11px] text-slate-400">All caught up</p>
                      </div>
                    ) : (
                      filteredAlerts.map(item => (
                        <div
                          key={item.id}
                          onClick={() => {
                            setIsNotifOpen(false);
                            if (item.caseId) window.location.href = `/case-logs/${item.caseId}`;
                          }}
                          className="px-4 py-3.5 hover:bg-slate-50/80 cursor-pointer transition-colors flex items-center justify-between gap-3 group"
                        >
                          <div className="flex items-center gap-3 min-w-0">
                            {/* Circular Icon Avatar (Matches Mockup) */}
                            <div 
                              className={`w-9 h-9 rounded-full flex items-center justify-center flex-shrink-0 transition-transform duration-200 group-hover:scale-105 ${
                                item.isDarkIcon 
                                  ? 'bg-[#18191d] text-white shadow-sm' 
                                  : 'bg-slate-100 text-slate-600'
                              }`}
                            >
                              <Users size={16} />
                            </div>

                            {/* Title & Subtitle */}
                            <div className="min-w-0">
                              <h4 className="text-[13px] font-bold text-slate-900 group-hover:text-indigo-600 transition-colors truncate">
                                {item.title}
                              </h4>
                              <p className="text-[11px] text-slate-400 truncate mt-0.5">
                                {item.subtitle}
                              </p>
                            </div>
                          </div>

                          {/* Timestamp */}
                          <span className="text-[11px] font-medium text-slate-400 whitespace-nowrap flex-shrink-0">
                            {item.timeStr}
                          </span>
                        </div>
                      ))
                    )}
                  </div>

                  {/* Clean Bottom Bar */}
                  <div className="p-3 bg-white border-t border-slate-100 text-center">
                    <Link
                      href="/case-logs"
                      onClick={() => setIsNotifOpen(false)}
                      className="text-xs font-semibold text-slate-600 hover:text-slate-950 transition-colors inline-block"
                    >
                      View all case logs &rarr;
                    </Link>
                  </div>

                </div>
              )}
            </div>

          </div>
        </header>

        {/* Dynamic Page Content */}
        <div className="flex-1 overflow-y-auto w-full custom-scrollbar flex flex-col justify-between">
          <div className="flex-1">
            {children}
          </div>
          <div className="mt-12 w-full">
            <Footer />
          </div>
        </div>

        {/* Global Notification Toast */}
        <div className={`absolute top-24 right-8 z-50 transition-all duration-300 transform ${notificationMsg ? 'translate-y-0 opacity-100' : '-translate-y-10 opacity-0 pointer-events-none'}`}>
          <div className="bg-white rounded-2xl shadow-2xl p-4 flex items-center gap-4 border border-slate-100">
            <div className="w-10 h-10 rounded-full bg-indigo-50 flex items-center justify-center text-indigo-600">
              <Bell size={18} className="animate-bounce" />
            </div>
            <div>
              <p className="text-xs font-bold text-slate-400 uppercase tracking-wider">System Alert</p>
              <p className="text-sm font-bold text-slate-800">{notificationMsg}</p>
            </div>
            <button onClick={() => setNotificationMsg(null)} className="ml-4 text-slate-400 hover:text-slate-700">
              <span className="text-lg">&times;</span>
            </button>
          </div>
        </div>

        {/* Team Modal (Authentic SIH Developers Roster) */}
        {isTeamModalOpen && <TeamModal onClose={() => setIsTeamModalOpen(false)} />}
        
      </div>
    </div>
  );
}
