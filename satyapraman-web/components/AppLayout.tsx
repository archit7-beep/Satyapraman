"use client";

import React, { useState, useEffect } from "react";
import { supabase } from "@/lib/supabase";
import { 
  Microscope, Search, ClipboardList, ShieldCheck, 
  Timer, AlertCircle, FileSignature, TrendingUp, Lock, Bell, Home, BarChart2,
  Grid, Folder, FlaskConical, PieChart, FileText
} from "lucide-react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import Footer from "./Footer";


export default function AppLayout({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();
  
  let activeTab = 'Dashboard';
  if (pathname) {
    if (pathname.includes('/case-logs')) activeTab = 'Case Logs';
    if (pathname.includes('/test-kits')) activeTab = 'Test Kits';
    if (pathname.includes('/analytics')) activeTab = 'Analytics';
    if (pathname.includes('/reports')) activeTab = 'Reports';
  }

  const [notificationMsg, setNotificationMsg] = useState<string | null>(null);
  const [hasUnread, setHasUnread] = useState(false);
  const [notificationsList, setNotificationsList] = useState<{id: string | number, msg: string, time: Date, caseId?: string}[]>([]);

  useEffect(() => {
    // Fetch initial recent scans for notifications
    const fetchRecentScans = async () => {
      const { data } = await supabase
        .from('scans')
        .select('*')
        .order('created_at', { ascending: false })
        .limit(5);
        
      if (data) {
        setNotificationsList(data.map(scan => ({
          id: scan.id || Date.now(),
          msg: `Case ${scan.id.split('-')[0].toUpperCase()} logged by ${scan.operator_id}`,
          time: new Date(scan.created_at),
          caseId: scan.id
        })));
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
          msg: `Case ${scan.id?.split('-')[0]?.toUpperCase()} logged by ${scan.operator_id}`,
          time: new Date(scan.created_at || new Date()),
          caseId: scan.id
        }, ...prev]);
        // Hide popup after 5 seconds
        setTimeout(() => setNotificationMsg(null), 5000);
      })
      .subscribe();

    return () => {
      supabase.removeChannel(subscription);
    };
  }, []);
  
  const navLinks = [
    { name: 'Dashboard', href: '/dashboard' },
    { name: 'Case Logs', href: '/case-logs' },
    { name: 'Test Kits', href: '/test-kits' }
  ];

  return (
    <div className="bg-[#f4f7f9] text-slate-900 font-sans h-screen w-screen overflow-hidden flex flex-col selection:bg-indigo-500 selection:text-white">
      <style dangerouslySetInnerHTML={{__html: `
        .shadow-soft { box-shadow: 0 10px 30px rgba(0, 0, 0, 0.05); }
        .glass-panel { background: rgba(255, 255, 255, 0.15); backdrop-filter: blur(12px); border: 1px solid rgba(255,255,255,0.2); }
      `}} />

      {/* Main App Container */}
      <div className="w-full h-full max-w-[2400px] mx-auto overflow-hidden flex flex-col relative">
        
        {/* Sleek Minimalist Header */}
        <header className="flex justify-between items-center px-8 md:px-12 py-6 w-full z-40 bg-transparent flex-shrink-0">
          <Link href="/dashboard" className="flex items-center gap-2 group">
            <div className="flex items-center justify-center w-20 h-20">
              <img src="/app-logo.png" alt="Logo" className="w-full h-full object-contain mix-blend-multiply group-hover:scale-105 transition-transform duration-300" />
            </div>
            <span className="text-2xl font-bold tracking-tight text-slate-800 hidden md:block">satyapraman</span>
          </Link>

          {/* Center Pill Nav */}
          <nav className="hidden lg:flex items-center gap-4 font-medium text-sm text-slate-500 bg-white rounded-full px-3 py-2.5 shadow-sm border border-slate-100">
            {navLinks.map(link => {
              const isActive = activeTab === link.name;
              
              // Map Icons
              let Icon = Grid;
              if (link.name === 'Case Logs') Icon = Folder;
              if (link.name === 'Test Kits') Icon = FlaskConical;
              if (link.name === 'Analytics') Icon = PieChart;
              if (link.name === 'Reports') Icon = FileText;

              return (
                <Link 
                  key={link.name} 
                  href={link.href} 
                  title={link.name}
                  className={`flex items-center rounded-full transition-all duration-300 ease-out transform ${
                    isActive 
                      ? 'px-6 py-2.5 gap-2 font-bold bg-slate-100 text-slate-900 shadow-sm' 
                      : 'p-2.5 gap-0 text-slate-400 hover:scale-110 hover:bg-indigo-50 hover:text-indigo-600 hover:shadow-sm'
                  }`}
                >
                  <Icon size={isActive ? 16 : 18} className="flex-shrink-0" />
                  <span className={`overflow-hidden whitespace-nowrap transition-all duration-300 ease-out ${isActive ? 'max-w-[200px] opacity-100' : 'max-w-0 opacity-0'}`}>
                    {link.name}
                  </span>
                </Link>
              );
            })}
          </nav>

          {/* Profile & Actions */}
          <div className="flex items-center gap-6">
            <div 
              className="relative group"
              onMouseEnter={() => {
                setHasUnread(false);
                setNotificationMsg(null);
              }}
            >
              <button className="w-10 h-10 rounded-full bg-white flex items-center justify-center text-slate-600 shadow-sm transition relative focus:outline-none border border-slate-100">
                <Bell size={18} strokeWidth={2} />
                {hasUnread && <span className="absolute top-2 right-2 w-2 h-2 rounded-full bg-indigo-500 border border-white"></span>}
              </button>

              {/* Notifications Dropdown */}
              <div className="absolute right-0 mt-4 w-72 z-50 transform origin-top-right transition-all duration-200 opacity-0 invisible group-hover:opacity-100 group-hover:visible translate-y-2 group-hover:translate-y-0">
                <div className="bg-white rounded-2xl shadow-xl border border-slate-100 overflow-hidden">
                  <div className="p-4 border-b border-slate-100 bg-white flex justify-between items-center">
                    <h3 className="text-xs font-bold text-slate-900 tracking-tight">Notifications</h3>
                    <button 
                      onClick={() => setNotificationsList([])} 
                      className="text-[10px] font-bold text-indigo-500 hover:text-indigo-700 uppercase"
                    >
                      Clear all
                    </button>
                  </div>
                  <div className="max-h-80 overflow-y-auto">
                    {notificationsList.length === 0 ? (
                      <div className="p-6 text-center text-slate-400 text-xs font-bold uppercase tracking-wider">No new notifications</div>
                    ) : (
                      notificationsList.map(notif => (
                        <div 
                          key={notif.id} 
                          onClick={() => { if(notif.caseId) window.location.href = `/case-logs/${notif.caseId}`; }}
                          className="p-4 border-b border-slate-50 hover:bg-slate-50 transition-colors cursor-pointer group/notif"
                        >
                          <div className="flex items-start gap-3">
                            <div className="w-8 h-8 rounded-full bg-indigo-50 flex-shrink-0 flex items-center justify-center text-indigo-500 mt-0.5">
                              <Bell size={14} />
                            </div>
                            <div>
                              <p className="text-sm font-semibold text-slate-700 leading-tight">{notif.msg}</p>
                              <p className="text-[10px] font-bold text-slate-400 mt-1.5 uppercase tracking-wide">{notif.time.toLocaleTimeString()}</p>
                            </div>
                          </div>
                        </div>
                      ))
                    )}
                  </div>
                </div>
              </div>
            </div>
            <div className="relative group ml-1">
              <div className="focus:outline-none hover:scale-105 transition-transform cursor-pointer">
                <img src="https://ui-avatars.com/api/?name=Officer+A&background=f3e8ff&color=6366f1&bold=true" alt="User" className="w-10 h-10 rounded-full shadow-soft" />
              </div>
              
              {/* Hover Dropdown */}
              <div className="absolute right-0 mt-4 w-36 opacity-0 invisible group-hover:opacity-100 group-hover:visible transition-all duration-200 transform origin-top-right translate-y-2 group-hover:translate-y-0 z-50 pt-2">
                <button 
                  onClick={() => {
                    sessionStorage.removeItem("satyapraman_auth");
                    window.location.href = "/";
                  }}
                  className="w-full bg-white shadow-xl rounded-xl py-3 px-4 text-xs font-bold text-red-500 hover:bg-red-50 hover:text-red-600 transition-colors flex items-center justify-center gap-2 border border-red-100"
                >
                  <span className="w-1.5 h-1.5 rounded-full bg-red-500"></span>
                  SIGN OUT
                </button>
              </div>
            </div>
          </div>
        </header>

        {/* Dynamic Page Content */}
        <div className="flex-1 overflow-y-auto w-full custom-scrollbar">
          {children}
          <div className="mt-12">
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
        
      </div>
    </div>
  );
}
