"use client";

import React, { useState, useEffect } from "react";
import { 
  Microscope, Search, Bell, Copy, Check, ChevronLeft, ChevronRight, 
  Filter, Calendar, UserCheck, ShieldAlert, ChevronDown, Download
} from "lucide-react";
import { supabase } from "@/lib/supabase";
import AppLayout from "@/components/AppLayout";

type ScanLog = {
  id: string;
  created_at: string;
  operator_id: string;
  latitude: number | null;
  longitude: number | null;
  presumptive_result: string;
  cryptographic_hash: string;
  image_url: string | null;
  pdf_url: string | null;
};

export default function CaseLogs() {
  const [copiedHash, setCopiedHash] = useState<string | null>(null);
  const [logs, setLogs] = useState<ScanLog[]>([]);
  const [loading, setLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState("");
  const [sortMode, setSortMode] = useState<"newest" | "oldest" | "positive" | "negative">("newest");
  const [isSortOpen, setIsSortOpen] = useState(false);
  const [selectedIds, setSelectedIds] = useState<string[]>([]);

  const handleToggleSelectAll = () => {
    if (selectedIds.length === processedLogs.length && processedLogs.length > 0) {
      setSelectedIds([]);
    } else {
      setSelectedIds(processedLogs.map(l => l.id));
    }
  };

  const handleToggleSelectRow = (id: string) => {
    setSelectedIds(prev => 
      prev.includes(id) ? prev.filter(item => item !== id) : [...prev, id]
    );
  };

  const handleExportSelectedCSV = () => {
    const selectedLogs = logs.filter(l => selectedIds.includes(l.id));
    if (selectedLogs.length === 0) return;
    const headers = "Case ID,Timestamp,Operator ID,Presumptive Result,GPS Latitude,GPS Longitude,Cryptographic Hash,Dossier URL\n";
    const rows = selectedLogs.map(l => 
      `"CASE-${l.id.split('-')[0].toUpperCase()}","${l.created_at}","${l.operator_id}","${l.presumptive_result}",${l.latitude || ''},${l.longitude || ''},"${l.cryptographic_hash || ''}","${l.pdf_url || ''}"`
    ).join("\n");
    const blob = new Blob([headers + rows], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.setAttribute("href", url);
    link.setAttribute("download", `Satyapraman_Selected_Cases_${new Date().toISOString().slice(0, 10)}.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
  };

  const processedLogs = logs.filter(log => {
    if (searchQuery) {
      const q = searchQuery.toLowerCase();
      const caseId = `case-${log.id.split('-')[0].toLowerCase()}`;
      const matchesText = log.id.toLowerCase().includes(q) ||
                          caseId.includes(q) ||
                          log.operator_id.toLowerCase().includes(q) ||
                          (log.cryptographic_hash && log.cryptographic_hash.toLowerCase().includes(q));
      if (!matchesText) return false;
    }
    const isPositive = log.presumptive_result?.toLowerCase() === 'positive';
    if (sortMode === 'positive' && !isPositive) return false;
    if (sortMode === 'negative' && isPositive) return false;
    
    return true;
  }).sort((a, b) => {
    if (sortMode === 'oldest') {
      return new Date(a.created_at).getTime() - new Date(b.created_at).getTime();
    }
    return new Date(b.created_at).getTime() - new Date(a.created_at).getTime();
  });

  // Fetch initial data
  useEffect(() => {
    const fetchScans = async () => {
      const { data, error } = await supabase
        .from('scans')
        .select('*')
        .order('created_at', { ascending: false });

      if (error) {
        console.error("Error fetching scans:", error);
      } else if (data) {
        setLogs(data);
      }
      setLoading(false);
    };

    fetchScans();

    // Subscribe to realtime inserts and updates
    const subscription = supabase
      .channel('public:scans')
      .on('postgres_changes', { event: 'INSERT', schema: 'public', table: 'scans' }, (payload) => {
        setLogs((currentLogs) => [payload.new as ScanLog, ...currentLogs]);
      })
      .on('postgres_changes', { event: 'UPDATE', schema: 'public', table: 'scans' }, (payload) => {
        setLogs((currentLogs) => currentLogs.map(log => log.id === payload.new.id ? payload.new as ScanLog : log));
      })
      .subscribe();

    return () => {
      supabase.removeChannel(subscription);
    };
  }, []);

  const handleCopy = (hash: string) => {
    navigator.clipboard.writeText(hash);
    setCopiedHash(hash);
    setTimeout(() => setCopiedHash(null), 2000);
  };

  const getStatusBadge = (status: string) => {
    const lowerStatus = status?.toLowerCase() || '';
    if (lowerStatus === 'positive') return <span className="px-3 py-1 bg-red-100 text-red-700 rounded-full text-xs font-semibold">Positive</span>;
    if (lowerStatus === 'negative') return <span className="px-3 py-1 bg-emerald-100 text-emerald-700 rounded-full text-xs font-semibold">Negative</span>;
    return <span className="px-3 py-1 bg-amber-100 text-amber-700 rounded-full text-xs font-semibold capitalize">{status || 'Unknown'}</span>;
  };

  return (
    <>
        <style dangerouslySetInnerHTML={{__html: `
          .crextio-row:hover { background-color: #e6e6fa; border-radius: 9999px; transform: scale(1.01); transition: all 0.2s ease; box-shadow: 0 4px 15px rgba(230,230,250,0.6); }
        `}} />
        <main className="flex-1 px-4 md:px-8 lg:px-12 flex flex-col gap-6 w-full max-w-[2200px] mx-auto relative pb-32">
          
          <div className="flex justify-between items-end mb-8 mt-4">
            <div>
              <h1 className="text-6xl font-black text-slate-900 tracking-tighter leading-none">Case <span className="text-slate-400">Logs.</span></h1>
            </div>
          </div>


          {/* Main Crextio Table Container */}
          <div className="bg-white rounded-[2.5rem] shadow-soft border-0 flex flex-col overflow-hidden p-8 md:p-12 relative">
            
            {/* Control Bar (Crextio Style Pills) */}
            <div className="flex flex-wrap lg:flex-nowrap justify-between items-center gap-4 mb-6">
              
              <div className="flex flex-wrap items-center gap-2">
                <div className="relative">
                  <button 
                    onClick={() => setIsSortOpen(!isSortOpen)}
                    className="bg-white px-5 py-2.5 rounded-full text-xs font-medium text-slate-600 shadow-sm flex items-center gap-2 hover:bg-slate-50 transition-colors"
                  >
                    Filter & Sort <ChevronDown size={14} className="text-slate-400" />
                  </button>
                  {isSortOpen && (
                    <div className="absolute left-0 mt-2 w-44 bg-white rounded-xl shadow-lg border border-slate-100 py-1 z-50 overflow-hidden">
                      <button onClick={() => { setSortMode('newest'); setIsSortOpen(false); }} className={`w-full text-left px-4 py-2.5 text-xs font-medium hover:bg-slate-50 transition-colors ${sortMode === 'newest' ? 'text-indigo-600 bg-indigo-50/50' : 'text-slate-600'}`}>Newest First</button>
                      <button onClick={() => { setSortMode('oldest'); setIsSortOpen(false); }} className={`w-full text-left px-4 py-2.5 text-xs font-medium hover:bg-slate-50 transition-colors ${sortMode === 'oldest' ? 'text-indigo-600 bg-indigo-50/50' : 'text-slate-600'}`}>Oldest First</button>
                      <button onClick={() => { setSortMode('positive'); setIsSortOpen(false); }} className={`w-full text-left px-4 py-2.5 text-xs font-medium hover:bg-slate-50 transition-colors ${sortMode === 'positive' ? 'text-red-600 bg-red-50/50' : 'text-slate-600'}`}>Show Positive</button>
                      <button onClick={() => { setSortMode('negative'); setIsSortOpen(false); }} className={`w-full text-left px-4 py-2.5 text-xs font-medium hover:bg-slate-50 transition-colors ${sortMode === 'negative' ? 'text-[#3d8c1c] bg-[#eaffd9]/50' : 'text-slate-600'}`}>Show Negative</button>
                    </div>
                  )}
                </div>

                {sortMode !== 'newest' && (
                  <div className="flex items-center gap-1.5 px-3 py-1.5 bg-indigo-50 border border-indigo-100 text-indigo-700 rounded-full text-xs font-bold animate-scale-up">
                    <span className="capitalize">Filter: {sortMode}</span>
                    <button onClick={() => setSortMode('newest')} className="hover:text-indigo-900 font-black ml-1 text-sm leading-none" title="Clear Filter">
                      &times;
                    </button>
                  </div>
                )}
                
                <div className="relative ml-2">
                  <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={14} />
                  <input 
                    type="text" 
                    placeholder="Search by Case ID..." 
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                    className="w-64 pl-10 pr-4 py-2.5 bg-white rounded-full text-xs font-medium focus:ring-2 focus:ring-[#ffd966] outline-none shadow-sm text-slate-700 placeholder:text-slate-400"
                  />
                </div>
              </div>

            </div>

            {/* Table */}
            <div className="overflow-x-auto bg-white rounded-[2rem] p-4 border border-slate-100">
              <table className="w-full text-left border-collapse border-spacing-0">
                <thead>
                  <tr className="text-xs font-medium text-slate-500">
                    <th className="py-4 px-4 w-12 text-center">
                      <input 
                        type="checkbox" 
                        checked={processedLogs.length > 0 && selectedIds.length === processedLogs.length}
                        onChange={handleToggleSelectAll}
                        className="rounded border-gray-300 w-4 h-4 cursor-pointer align-middle accent-indigo-600" 
                      />
                    </th>
                    <th className="py-4 px-6 whitespace-nowrap"><span className="flex items-center gap-1"><span className="text-[10px]">↕</span> Case ID</span></th>
                    <th className="py-4 px-6 whitespace-nowrap"><span className="flex items-center gap-1"><span className="text-[10px]">↕</span> Timestamp</span></th>
                    <th className="py-4 px-6 whitespace-nowrap"><span className="flex items-center gap-1"><span className="text-[10px]">↕</span> Operator</span></th>
                    <th className="py-4 px-6 whitespace-nowrap"><span className="flex items-center gap-1"><span className="text-[10px]">↕</span> Location</span></th>
                    <th className="py-4 px-6 whitespace-nowrap"><span className="flex items-center gap-1"><span className="text-[10px]">↕</span> Hash</span></th>
                    <th className="py-4 px-6 whitespace-nowrap"><span className="flex items-center gap-1"><span className="text-[10px]">↕</span> Result</span></th>
                    <th className="py-4 px-6 whitespace-nowrap text-right">Dossier</th>
                  </tr>
                </thead>
                <tbody className="text-sm font-medium">
                  {loading ? (
                    <tr>
                      <td colSpan={8} className="py-12 text-center text-slate-500 font-bold">
                        Loading secure evidentiary logs...
                      </td>
                    </tr>
                  ) : processedLogs.length === 0 ? (
                    <tr>
                      <td colSpan={8} className="py-12 text-center text-slate-500 font-bold">
                        {searchQuery || sortMode !== 'newest' ? "No records match your filters." : "No records found in database."}
                      </td>
                    </tr>
                  ) : (
                    processedLogs.map((log, idx) => (
                      <React.Fragment key={log.id}>
                        <tr className="group cursor-pointer transition-colors duration-300 ease-in-out hover:bg-[#2196F3]" onClick={() => window.location.href = `/case-logs/${log.id}`}>
                          <td className="py-4 px-4 text-center">
                            <input 
                              type="checkbox" 
                              checked={selectedIds.includes(log.id)}
                              onChange={() => handleToggleSelectRow(log.id)}
                              className="rounded border-gray-300 w-4 h-4 cursor-pointer align-middle accent-indigo-600" 
                              onClick={(e) => e.stopPropagation()} 
                            />
                          </td>
                          <td className="py-4 px-6 text-slate-800 font-bold tracking-wider whitespace-nowrap transition-colors duration-300 ease-in-out group-hover:text-white">
                            CASE-{log.id.split('-')[0].toUpperCase()}
                          </td>
                          <td className="py-4 px-6 text-slate-800 whitespace-nowrap transition-colors duration-300 ease-in-out group-hover:text-white">
                            {new Date(log.created_at).toLocaleDateString('en-US', {month: 'short', day: 'numeric', year: 'numeric'})}
                          </td>
                          <td className="py-4 px-6 text-slate-600 whitespace-nowrap transition-colors duration-300 ease-in-out group-hover:text-white">
                            <div className="flex items-center gap-3">
                              <div className="w-8 h-8 rounded-full bg-slate-200 overflow-hidden flex items-center justify-center border border-white">
                                <img src={`https://ui-avatars.com/api/?name=${log.operator_id}&background=random&color=fff&bold=true`} alt="Op" />
                              </div>
                              {log.operator_id}
                            </div>
                          </td>
                          <td className="py-4 px-6 text-slate-600 whitespace-nowrap transition-colors duration-300 ease-in-out group-hover:text-white">
                            <div className="flex items-center gap-2">
                              <span className="text-base">📍</span> {log.latitude ? 'Verified GPS' : 'Offline'}
                            </div>
                          </td>
                          <td className="py-4 px-6 text-slate-600 font-mono text-xs whitespace-nowrap transition-colors duration-300 ease-in-out group-hover:text-white">
                            {log.cryptographic_hash?.substring(0, 12)}...
                          </td>
                          <td className="py-4 px-6 whitespace-nowrap">
                            {log.presumptive_result.toLowerCase() === 'positive' ? (
                               <span className="px-3 py-1 bg-red-100/80 text-red-700 rounded-full text-xs flex items-center gap-1.5 w-max">
                                 <span className="w-1.5 h-1.5 rounded-full bg-red-500"></span> Positive
                               </span>
                            ) : (
                               <span className="px-3 py-1 bg-[#eaffd9]/80 text-[#3d8c1c] rounded-full text-xs flex items-center gap-1.5 w-max">
                                 <span className="w-1.5 h-1.5 rounded-full bg-[#3d8c1c]"></span> Negative
                               </span>
                            )}
                          </td>
                          <td className="py-4 px-6 text-right whitespace-nowrap">
                              {log.pdf_url ? (
                              <button onClick={(e) => { e.stopPropagation(); if (log.pdf_url) window.open(log.pdf_url, '_blank'); }} className="text-slate-400 transition-all duration-300 ease-in-out group-hover:text-white hover:scale-110">
                                  <Download size={16} />
                                </button>
                              ) : (
                                <span className="text-slate-300"><Download size={16} /></span>
                              )}
                          </td>
                        </tr>
                        {idx < logs.length - 1 && (
                          <tr>
                            <td colSpan={7} className="px-6 py-0">
                               <div className="w-full border-t border-dashed border-slate-300/60"></div>
                            </td>
                          </tr>
                        )}
                      </React.Fragment>
                    ))
                  )}
                </tbody>
              </table>
            </div>

            {/* Pagination Space */}
            <div className="pt-6 flex justify-center text-sm font-medium text-slate-500">
               <span className="bg-white/50 px-4 py-1.5 rounded-full">Showing {logs.length} entries</span>
            </div>

          </div>

          {/* Floating Batch Action Bar */}
          {selectedIds.length > 0 && (
            <div className="fixed bottom-8 left-1/2 -translate-x-1/2 z-50 bg-slate-900 text-white px-6 py-3.5 rounded-full shadow-2xl flex items-center gap-5 border border-slate-700 animate-slide-up-fade">
              <div className="flex items-center gap-2">
                <span className="w-2.5 h-2.5 rounded-full bg-emerald-400 animate-pulse"></span>
                <span className="text-xs font-bold tracking-tight">
                  {selectedIds.length} {selectedIds.length === 1 ? 'case' : 'cases'} selected
                </span>
              </div>

              <div className="h-4 w-px bg-slate-700" />

              <button 
                onClick={handleExportSelectedCSV}
                className="inline-flex items-center gap-2 text-xs font-bold bg-white text-slate-900 hover:bg-slate-100 px-4 py-1.5 rounded-full shadow-sm transition-all hover:scale-105 active:scale-95"
              >
                <Download size={13} /> Export Selected (CSV)
              </button>

              <button 
                onClick={() => setSelectedIds([])}
                className="text-xs font-semibold text-slate-400 hover:text-white transition-colors"
              >
                Clear
              </button>
            </div>
          )}
        </main>
    </>
  );
}
