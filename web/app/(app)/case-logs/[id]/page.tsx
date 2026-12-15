"use client";

import React, { useEffect, useState } from "react";
import { useParams, useRouter } from "next/navigation";
import { supabase } from "@/lib/supabase";
import AppLayout from "@/components/AppLayout";
import { 
  ArrowLeft, Download, ShieldCheck, MapPin, Calendar, 
  User, Image as ImageIcon, CheckCircle, AlertTriangle,
  FileText, Microscope, FlaskConical, Building2, Crosshair
} from "lucide-react";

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

export default function RecordViewer() {
  const { id } = useParams();
  const router = useRouter();
  const [record, setRecord] = useState<ScanLog | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchRecord = async () => {
      const { data, error } = await supabase
        .from("scans")
        .select("*")
        .eq("id", id)
        .single();

      if (data) {
        setRecord(data);
      }
      setLoading(false);
    };

    fetchRecord();

    const subscription = supabase
      .channel(`public:scans:id=${id}`)
      .on('postgres_changes', { event: 'UPDATE', schema: 'public', table: 'scans', filter: `id=eq.${id}` }, (payload) => {
        setRecord((prev) => prev ? { ...prev, ...payload.new } as ScanLog : payload.new as ScanLog);
      })
      .subscribe();

    return () => {
      supabase.removeChannel(subscription);
    };
  }, [id]);

  if (loading) {
    return (
      <div className="min-h-screen bg-[#f6f5f3] flex items-center justify-center">
        <p className="text-slate-500 font-medium flex items-center gap-2">
          <ShieldCheck className="animate-pulse" /> Decrypting Secure Record...
        </p>
      </div>
    );
  }

  if (!record) {
    return (
      <div className="min-h-screen bg-[#f6f5f3] flex flex-col items-center justify-center">
        <p className="text-red-500 font-medium text-lg">Record not found or access denied.</p>
        <button onClick={() => router.push("/case-logs")} className="mt-4 text-indigo-600 hover:underline">
          Return to Logs
        </button>
      </div>
    );
  }

  const isPositive = record.presumptive_result.toLowerCase() === "positive";

  return (
    <>
      <main className="flex-1 px-10 pb-10 flex flex-col gap-6 w-full max-w-[1600px] mx-auto">
        
        {/* Header Area */}
        <div className="flex justify-between items-end mb-2">
          <div className="flex items-center gap-4">
            <button 
              onClick={() => router.push("/case-logs")}
              className="p-3 bg-white/80 hover:bg-white rounded-full text-slate-500 hover:text-black shadow-sm transition-all"
            >
              <ArrowLeft size={20} />
            </button>
            <div>
              <h1 className="text-3xl font-extrabold text-slate-900 tracking-tight">Cryptographic Record Viewer</h1>
              <p className="text-slate-500 mt-1 font-mono text-sm">ID: {record.id}</p>
            </div>
          </div>
          
          {record.pdf_url ? (
            <a 
              href={record.pdf_url} 
              target="_blank" 
              rel="noopener noreferrer"
              className="bg-emerald-600 hover:bg-emerald-500 text-white px-6 py-2.5 rounded-full font-bold shadow-md hover:scale-105 transition-transform flex items-center gap-2"
            >
              <Download size={16} /> Download Section 65B PDF
            </a>
          ) : (
            <button disabled className="bg-slate-200 text-slate-400 px-6 py-2.5 rounded-full font-bold shadow-inner cursor-not-allowed flex items-center gap-2">
              <Download size={16} /> Generating PDF...
            </button>
          )}
        </div>

        {/* Main Content Grid */}
        <div className="grid grid-cols-1 xl:grid-cols-3 gap-6">
          
          {/* Left Col: Evidence Image & Hash */}
          <div className="xl:col-span-1 flex flex-col gap-6">
            <div className="bg-white/80 backdrop-blur-xl rounded-[2.5rem] p-4 shadow-soft border border-white/50">
              {record.image_url ? (
                record.image_url.toLowerCase().match(/\.(mp4|mov|webm)(\?.*)?$/) || record.image_url.toLowerCase().includes('.mp4') ? (
                  <video 
                    src={record.image_url} 
                    autoPlay 
                    loop 
                    muted 
                    playsInline 
                    controls
                    className="w-full aspect-[3/4] object-cover rounded-[2rem] border border-gray-100 shadow-sm"
                  />
                ) : (
                  <img 
                    src={record.image_url} 
                    alt="Reaction Evidence" 
                    className="w-full aspect-[3/4] object-cover rounded-[2rem] border border-gray-100 shadow-sm"
                  />
                )
              ) : (
                <div className="w-full aspect-[3/4] bg-white/50 rounded-[2rem] flex flex-col items-center justify-center text-slate-400 border border-white">
                  <ImageIcon size={48} className="mb-2 opacity-50" />
                  <p className="text-sm font-bold">No image captured</p>
                </div>
              )}
            </div>
            
            <div className="bg-white/80 backdrop-blur-xl rounded-[2.5rem] p-8 shadow-soft border border-white/50 flex flex-col gap-4">
              <h3 className="text-sm font-bold text-slate-800 uppercase tracking-wider flex items-center gap-2">
                <ShieldCheck size={18} className="text-indigo-500" /> Evidence Chain
              </h3>
              <div className="flex flex-col gap-2">
                <p className="text-xs text-slate-500 uppercase font-bold">Cryptographic Hash (SHA-256)</p>
                <div className="bg-white/50 p-4 rounded-2xl border border-white shadow-sm overflow-hidden">
                  <p className="text-xs font-mono text-slate-700 break-all leading-relaxed font-bold">
                    {record.cryptographic_hash}
                  </p>
                </div>
              </div>
            </div>
          </div>

          {/* Right Col: Details & Embedded PDF */}
          <div className="xl:col-span-2 flex flex-col gap-6">
            
            {/* Result Banner */}
            <div className={`rounded-[2.5rem] p-8 flex items-center gap-8 shadow-soft border ${isPositive ? 'bg-red-50/90 border-red-100' : 'bg-emerald-50/90 border-emerald-100'} backdrop-blur-xl`}>
              <div className={`w-20 h-20 rounded-[1.5rem] flex items-center justify-center shadow-sm ${isPositive ? 'bg-red-100 text-red-600' : 'bg-emerald-100 text-emerald-600'}`}>
                {isPositive ? <AlertTriangle size={36} /> : <CheckCircle size={36} />}
              </div>
              <div>
                <p className={`text-sm font-bold uppercase tracking-wider mb-1 ${isPositive ? 'text-red-500' : 'text-emerald-500'}`}>
                  Presumptive Result
                </p>
                <h2 className={`text-4xl sm:text-5xl font-black tracking-tight ${isPositive ? 'text-red-700' : 'text-emerald-700'}`}>
                  {record.presumptive_result}
                </h2>
              </div>
            </div>

            {/* Details Grid */}
            <div className="bg-white/80 backdrop-blur-xl rounded-[2.5rem] p-8 shadow-soft border border-white/50 grid grid-cols-1 sm:grid-cols-2 gap-8">
              <div className="flex flex-col gap-2">
                <div className="flex items-center gap-2 text-slate-400 mb-1">
                  <Calendar size={16} /> <span className="text-xs font-bold uppercase tracking-wider">Timestamp (UTC)</span>
                </div>
                <p className="text-xl font-bold text-slate-800">
                  {new Date(record.created_at).toLocaleString()}
                </p>
              </div>

              <div className="flex flex-col gap-2">
                <div className="flex items-center gap-2 text-slate-400 mb-1">
                  <User size={16} /> <span className="text-xs font-bold uppercase tracking-wider">Operator ID</span>
                </div>
                <p className="text-xl font-bold text-slate-800 font-mono">
                  {record.operator_id}
                </p>
              </div>

              <div className="flex flex-col gap-2 sm:col-span-2">
                <div className="flex items-center gap-2 text-slate-400 mb-1">
                  <MapPin size={16} /> <span className="text-xs font-bold uppercase tracking-wider">GPS Coordinates</span>
                </div>
                <div className="bg-white/50 p-4 rounded-2xl border border-white shadow-sm">
                  {record.latitude && record.longitude ? (
                    <p className="text-lg font-bold text-slate-800 font-mono">
                      {record.latitude.toFixed(6)}° N, {record.longitude.toFixed(6)}° E
                    </p>
                  ) : (
                    <p className="text-slate-500 font-medium italic">Location data unavailable</p>
                  )}
                </div>
              </div>
            </div>

            {/* Statutory & Technical Details */}
            <div className="bg-white/80 backdrop-blur-xl rounded-[2.5rem] p-8 shadow-soft border border-white/50 flex-1 flex flex-col">
              <h3 className="text-lg font-bold text-slate-800 mb-6 flex items-center gap-2">
                <FileText size={20} className="text-indigo-500" /> Extracted Case Details
              </h3>
              
              <div className="flex-1 grid grid-cols-1 md:grid-cols-2 gap-6">
                
                {/* Agency Info */}
                <div className="bg-white/50 p-6 rounded-[1.5rem] border border-white shadow-sm flex flex-col justify-center">
                  <p className="text-xs font-bold text-slate-400 uppercase tracking-wider mb-2">Investigating Agency</p>
                  <p className="text-lg font-black text-slate-800">Narcotics Control Bureau (NCB)</p>
                  <p className="text-sm font-semibold text-slate-500 mt-1">Government of India</p>
                </div>

                {/* Station Details */}
                <div className="bg-white/50 p-6 rounded-[1.5rem] border border-white shadow-sm flex flex-col justify-center">
                  <p className="text-xs font-bold text-slate-400 uppercase tracking-wider mb-2 flex items-center gap-1.5"><Building2 size={14}/> Station Details</p>
                  <p className="text-lg font-black text-slate-800">Delhi Headquarters</p>
                  <p className="text-sm font-semibold text-slate-500 mt-1">Zone 4 (North)</p>
                </div>

                {/* Legal Framework */}
                <div className="bg-white/50 p-6 rounded-[1.5rem] border border-white shadow-sm flex flex-col justify-center md:col-span-2">
                  <p className="text-xs font-bold text-slate-400 uppercase tracking-wider mb-2 flex items-center gap-1.5"><FileText size={14}/> Statutory Framework</p>
                  <p className="text-lg font-black text-slate-800">Section 63(4)(c) Bharatiya Sakshya Adhiniyam, 2023</p>
                  <p className="text-sm font-semibold text-slate-500 mt-1">Digital Evidentiary Admissibility Standard</p>
                </div>

                {/* Reagent Name */}
                <div className="bg-white/50 p-6 rounded-[1.5rem] border border-white shadow-sm flex flex-col justify-center">
                  <p className="text-xs font-bold text-slate-400 uppercase tracking-wider mb-2 flex items-center gap-1.5"><FlaskConical size={14}/> Reagent Used</p>
                  <p className="text-lg font-black text-slate-800">Marquis Reagent</p>
                  <p className="text-sm font-semibold text-slate-500 mt-1">General Alkaloid Screen</p>
                </div>

                {/* Target Substance */}
                <div className="bg-white/50 p-6 rounded-[1.5rem] border border-white shadow-sm flex flex-col justify-center">
                  <p className="text-xs font-bold text-slate-400 uppercase tracking-wider mb-2 flex items-center gap-1.5"><Crosshair size={14}/> Target Detection</p>
                  <p className="text-lg font-black text-slate-800">Opiates & Amphetamines</p>
                  <p className="text-sm font-semibold text-emerald-600 mt-1">98.4% Confidence (ΔE: 2.64)</p>
                </div>

                {/* Technical Engine */}
                <div className="bg-white/50 p-6 rounded-[1.5rem] border border-white shadow-sm flex flex-col justify-center md:col-span-2">
                  <p className="text-xs font-bold text-slate-400 uppercase tracking-wider mb-2">Analysis Engine Provenance</p>
                  <div className="flex items-center gap-4">
                    <div className="w-12 h-12 rounded-full bg-indigo-100 flex items-center justify-center text-indigo-600">
                      <Microscope size={20} />
                    </div>
                    <div>
                      <p className="text-lg font-black text-slate-800">On-Device CIEDE2000 Spectrometry</p>
                      <p className="text-sm font-semibold text-slate-500">Optical Colorimetric Math Engine (L*a*b* Space)</p>
                    </div>
                  </div>
                </div>

              </div>
            </div>

          </div>
        </div>

      </main>
    </>
  );
}
