"use client";

import React, { useEffect, useRef, useState } from "react";
import Chart from "chart.js/auto";
import {
  Microscope, Search, Bell, ClipboardList, FlaskConical, ShieldCheck,
  Timer, MoreVertical, TrendingUp, TrendingDown, Lock, ChevronDown,
  ArrowRight, AlertCircle, FileSignature, UserCheck, Copy, Check,
  SlidersHorizontal, ArrowUpRight
} from "lucide-react";
import { supabase } from "@/lib/supabase";
import AppLayout from "@/components/AppLayout";
import Link from "next/link";

// --- Custom Center Text Plugin for Donut Chart ---
const centerTextPlugin = {
  id: 'centerText',
  beforeDraw: function (chart: any) {
    if (chart.config.type !== 'doughnut') return;
    const width = chart.width;
    const height = chart.height;
    const ctx = chart.ctx;

    ctx.restore();

    // Value text
    const fontSize1 = (height / 80).toFixed(2);
    ctx.font = `bold ${fontSize1}em Inter, sans-serif`;
    ctx.textBaseline = "middle";
    ctx.fillStyle = "#111827";
    const text1 = chart.config.options?.plugins?.centerText?.text1 || "";
    const textX1 = Math.round((width - ctx.measureText(text1).width) / 2);
    const textY1 = height / 2 - 12;
    if (text1) ctx.fillText(text1, textX1, textY1);

    // Label text
    const fontSize2 = (height / 180).toFixed(2);
    ctx.font = `500 ${fontSize2}em Inter, sans-serif`;
    ctx.fillStyle = "#6b7280";
    const text2 = chart.config.options?.plugins?.centerText?.text2 || "";
    const textX2 = Math.round((width - ctx.measureText(text2).width) / 2);
    const textY2 = height / 2 + 12;
    if (text2) ctx.fillText(text2, textX2, textY2);

    const text3 = chart.config.options?.plugins?.centerText?.text3 || "";
    const textX3 = Math.round((width - ctx.measureText(text3).width) / 2);
    const textY3 = height / 2 + 28;
    if (text3) ctx.fillText(text3, textX3, textY3);

    ctx.save();
  }
};

Chart.register(centerTextPlugin);
Chart.defaults.font.family = 'Inter, sans-serif';
Chart.defaults.color = '#9ca3af';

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

export default function ScansDashboard() {
  const trendChartRef = useRef<HTMLCanvasElement>(null);
  const substanceChartRef = useRef<HTMLCanvasElement>(null);

  const [totalTests, setTotalTests] = useState(0);
  const [positiveCount, setPositiveCount] = useState(0);
  const [negativeCount, setNegativeCount] = useState(0);
  const [inconclusiveCount, setInconclusiveCount] = useState(0);
  const [positiveRate, setPositiveRate] = useState("0.0");
  const [substanceData, setSubstanceData] = useState<number[]>([0, 0, 0, 0, 0]);
  const [trendLabels, setTrendLabels] = useState<string[]>([]);
  const [trendTotal, setTrendTotal] = useState<number[]>([]);
  const [trendPositive, setTrendPositive] = useState<number[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  const [recentScans, setRecentScans] = useState<ScanLog[]>([]);
  const [fullscreenImage, setFullscreenImage] = useState<string | null>(null);
  const [copiedHashId, setCopiedHashId] = useState<string | null>(null);

  const handleCopyHash = (hash: string, id: string) => {
    if (hash) {
      navigator.clipboard.writeText(hash);
      setCopiedHashId(id);
      setTimeout(() => setCopiedHashId(null), 2000);
    }
  };

  useEffect(() => {
    const fetchStats = async () => {
      const { data, error } = await supabase.from('scans').select('*').order('created_at', { ascending: false });
      if (data) {
        if (data.length > 0) {
          setRecentScans(data.slice(0, 3) as ScanLog[]);
        }
        setTotalTests(data.length);

        let meth = 0, cocaine = 0, opioids = 0, cathinones = 0, other = 0;
        let positives = 0;
        let negatives = 0;
        let inconclusive = 0;

        // Setup last 7 days buckets
        const days: { key: string, label: string, total: number, pos: number }[] = [];
        const dayNames = ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"];
        const now = new Date();
        now.setHours(0, 0, 0, 0); // start of today
        for (let i = 6; i >= 0; i--) {
          const d = new Date(now);
          d.setDate(now.getDate() - i);
          days.push({ key: `${d.getFullYear()}-${d.getMonth()}-${d.getDate()}`, label: dayNames[d.getDay()], total: 0, pos: 0 });
        }

        data.forEach(d => {
          const val = (d.presumptive_result || "").toLowerCase();
          const isInconclusive = val === 'unknown_chromatic_signature' || val.includes('inconclusive');
          const isNegative = val === 'negative' || val === 'no_color_change_detected';

          if (isInconclusive) {
            inconclusive++;
          } else if (isNegative) {
            negatives++;
          } else {
            positives++;
            if (val.includes('meth') || val.includes('amphet')) meth++;
            else if (val.includes('cocaine')) cocaine++;
            else if (val.includes('opioid') || val.includes('morphine') || val.includes('heroin') || val.includes('fentanyl')) opioids++;
            else if (val.includes('cathinone') || val.includes('flakka') || val.includes('bath salt')) cathinones++;
            else other++;
          }

          if (d.created_at) {
            const date = new Date(d.created_at);
            const key = `${date.getFullYear()}-${date.getMonth()}-${date.getDate()}`;
            const bucket = days.find(m => m.key === key);
            if (bucket) {
              bucket.total++;
              if (!isNegative) bucket.pos++;
            }
          }
        });

        setSubstanceData([meth, cocaine, opioids, cathinones, other]);
        setTrendLabels(days.map(m => m.label));
        setTrendTotal(days.map(m => m.total));
        setTrendPositive(days.map(m => m.pos));
        setPositiveCount(positives);
        setNegativeCount(negatives);
        setInconclusiveCount(inconclusive);

        if (data.length > 0) {
          setPositiveRate(((positives / data.length) * 100).toFixed(1));
        } else {
          setPositiveRate("0.0");
        }
      }
      setIsLoading(false);
    };

    fetchStats();

    const subscription = supabase
      .channel('public:scans-dashboard')
      .on('postgres_changes', { event: 'INSERT', schema: 'public', table: 'scans' }, () => {
        fetchStats();
      })
      .subscribe();

    return () => {
      supabase.removeChannel(subscription);
    };
  }, []);

  useEffect(() => {
    // --- Line Chart Configuration ---
    let trendChartInstance: Chart | null = null;
    if (trendChartRef.current) {
      const trendCtx = trendChartRef.current.getContext('2d');
      if (trendCtx) {
        const barGradient = trendCtx.createLinearGradient(0, 0, 0, 300);
        barGradient.addColorStop(0, 'rgba(199, 210, 254, 1)'); // indigo-200
        barGradient.addColorStop(1, 'rgba(238, 242, 255, 0.2)'); // indigo-50

        const activeBarGradient = trendCtx.createLinearGradient(0, 0, 0, 300);
        activeBarGradient.addColorStop(0, 'rgba(59, 130, 246, 1)'); // blue-500
        activeBarGradient.addColorStop(1, 'rgba(147, 197, 253, 0.5)'); // blue-300

        trendChartInstance = new Chart(trendCtx, {
          type: 'bar',
          data: {
            labels: trendLabels.length ? trendLabels : ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
            datasets: [
              {
                type: 'bar',
                label: 'Total Tests',
                data: trendTotal.length ? trendTotal : [32, 45, 55, 30, 42, 60, 50],
                backgroundColor: barGradient,
                hoverBackgroundColor: activeBarGradient,
                borderRadius: 8,
                borderSkipped: false,
                barPercentage: 0.6,
              },
              {
                type: 'line',
                label: 'Positive Results',
                data: trendPositive.length ? trendPositive : [12, 18, 25, 10, 20, 32, 22],
                borderColor: '#f43f5e', // rose-500
                borderWidth: 2,
                borderDash: [5, 5],
                tension: 0.4,
                fill: false,
                pointBackgroundColor: '#ffffff',
                pointBorderColor: '#f43f5e',
                pointBorderWidth: 2,
                pointRadius: 0,
                pointHoverRadius: 5
              }
            ]
          },
          options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
              legend: { display: false },
              tooltip: {
                mode: 'index',
                intersect: false,
                backgroundColor: 'rgba(255, 255, 255, 0.95)',
                titleColor: '#111827',
                bodyColor: '#4b5563',
                borderColor: '#e5e7eb',
                borderWidth: 1,
                padding: 12,
                boxPadding: 6,
                usePointStyle: true,
                titleFont: { size: 13, weight: 'bold' },
                bodyFont: { size: 12 }
              }
            },
            scales: {
              x: {
                grid: { display: false },
                border: { display: false },
                ticks: { font: { size: 11, weight: 500 } }
              },
              y: {
                border: { display: false },
                grid: { color: '#f3f4f6', drawTicks: false },
                ticks: {
                  font: { size: 11, weight: 500 },
                  stepSize: 1
                },
                beginAtZero: true
              }
            },
            interaction: { mode: 'nearest', axis: 'x', intersect: false }
          }
        });
      }
    }

    // --- Donut Chart Configuration ---
    let substanceChartInstance: Chart | null = null;
    if (substanceChartRef.current) {
      const substanceCtx = substanceChartRef.current.getContext('2d');
      if (substanceCtx) {
        // Calculate percentages for the tooltip and labels based on exact positive tests
        const totalPositives = substanceData.reduce((a, b) => a + b, 0);

        substanceChartInstance = new Chart(substanceCtx, {
          type: 'doughnut',
          data: {
            labels: ['Methamphetamine', 'Cocaine', 'Opioids', 'Other'],
            datasets: [{
              data: totalPositives > 0 ? [substanceData[0], substanceData[1], substanceData[2], substanceData[3] + substanceData[4]] : [0, 0, 0, 1], // fallback if 0
              backgroundColor: ['#415A8D', '#74BFE5', '#F794A8', '#cbd5e1'],
              borderWidth: 3,
              borderColor: '#ffffff',
              hoverOffset: 5,
              spacing: 2,
            }]
          },
          options: {
            responsive: true,
            maintainAspectRatio: false,
            cutout: '82%',
            plugins: {
              // @ts-expect-error Custom chart.js plugin
              centerText: {
                text1: totalPositives.toString(),
                text2: "Positives"
              },
              legend: {
                display: true,
                position: 'right',
                labels: {
                  boxWidth: 12,
                  font: { size: 10 }
                }
              },
              tooltip: {
                backgroundColor: 'rgba(255, 255, 255, 0.95)',
                titleColor: '#111827',
                bodyColor: '#4b5563',
                borderColor: '#e5e7eb',
                borderWidth: 1,
                padding: 10,
                displayColors: true,
                usePointStyle: true,
                callbacks: {
                  label: function (context: any) {
                    const value = context.raw;
                    const percentage = totalPositives > 0 ? ((value / totalPositives) * 100).toFixed(1) : "0";
                    return ' ' + context.label + ': ' + value + ' cases (' + percentage + '%)';
                  }
                }
              }
            }
          }
        });
      }
    }

    return () => {
      if (trendChartInstance) trendChartInstance.destroy();
      if (substanceChartInstance) substanceChartInstance.destroy();
    };
  }, [substanceData, positiveRate, trendLabels, trendTotal, trendPositive, isLoading]);

  // --- Heatmap Logic ---
  const cols = 14;
  const rows = 3;
  const colorClasses = [
    'bg-orange-100', 'bg-orange-200', 'bg-orange-300',
    'bg-purple-200', 'bg-purple-300', 'bg-fuchsia-200',
    'bg-blue-200', 'bg-indigo-200', 'bg-indigo-300',
    'bg-pink-200', 'bg-rose-200'
  ];
  const days = ['Sun', 'Mon', 'Tue'];

  const totalPositives = substanceData.reduce((a, b) => a + b, 0);
  const methPct = totalPositives > 0 ? ((substanceData[0] / totalPositives) * 100).toFixed(1) + '%' : '0.0%';
  const cocainePct = totalPositives > 0 ? ((substanceData[1] / totalPositives) * 100).toFixed(1) + '%' : '0.0%';
  const opioidsPct = totalPositives > 0 ? ((substanceData[2] / totalPositives) * 100).toFixed(1) + '%' : '0.0%';
  const cathinonesPct = totalPositives > 0 ? ((substanceData[3] / totalPositives) * 100).toFixed(1) + '%' : '0.0%';

  // Detection Rate Chart Math
  const dPosTotal = Math.max(1, totalPositives);
  const methRatio = substanceData[0] / dPosTotal;
  const cocaineRatio = substanceData[1] / dPosTotal;
  const opioidsRatio = substanceData[2] / dPosTotal;
  const otherRatio = (substanceData[3] + substanceData[4]) / dPosTotal;
  const CIRC = 2 * Math.PI * 38; // 238.761
  const STROKE = 14;
  const GAP = 1;

  const getSegmentProps = (startRatio: number, ratio: number) => {
    const arcLen = ratio * CIRC;
    let drawLen = arcLen - STROKE - GAP;
    let offset = 0;

    if (drawLen < 0) {
      drawLen = 0.001; // tiny dot
      offset = startRatio * CIRC + arcLen / 2 - drawLen / 2;
    } else {
      offset = startRatio * CIRC + STROKE / 2 + GAP / 2;
    }

    return {
      strokeDasharray: `${drawLen} 300`,
      strokeDashoffset: -offset
    };
  };

  const getPillStyle = (startRatio: number, ratio: number) => {
    if (ratio === 0) return { display: 'none' };
    const centerRatio = startRatio + ratio / 2;
    // Angle starting from top (-PI/2) going clockwise
    const angle = centerRatio * 2 * Math.PI - (Math.PI / 2);
    // Push the pill out beyond the r=38 circle
    const rPill = 52;
    const x = 50 + rPill * Math.cos(angle);
    const y = 50 + rPill * Math.sin(angle);
    return { left: `${x}%`, top: `${y}%`, transform: 'translate(-50%, -50%)' };
  };

  return (
    <main className="flex-1 px-4 md:px-8 lg:px-12 flex flex-col w-full max-w-[2200px] mx-auto pb-6">

      {/* MAIN GRID */}
      <div className="grid grid-cols-1 xl:grid-cols-12 gap-6 pt-2 flex-1">

        {/* Left: National Pipeline (Like "Revenue" in screenshot) */}
        <div className="animate-slide-up-fade xl:col-span-4 bg-white rounded-[2rem] p-8 shadow-[0_2px_10px_rgba(0,0,0,0.02)] border border-slate-100 flex flex-col relative overflow-hidden" style={{ animationDelay: '50ms' }}>
          <div className="flex justify-start items-start mb-6 relative z-10">
            <h3 className="text-slate-800 font-medium text-lg">Total Cases Pipeline</h3>
          </div>

          <div className="relative z-10">
            <p className="text-5xl font-bold text-slate-900 tracking-tight">{totalTests}</p>
            <div className="flex items-center gap-2 mt-4">
              <span className="bg-emerald-50 text-emerald-600 px-3 py-1 rounded-md text-xs font-bold flex items-center gap-1"><TrendingUp size={12} /> 18.4%</span>
              <span className="text-xs text-slate-400 font-medium">vs last month</span>
            </div>
          </div>

          <div className="relative flex-grow w-full min-h-[180px] mt-4">
            {isLoading ? (
              <div className="absolute inset-0 flex items-center justify-center bg-white/50 backdrop-blur-sm z-10">
                <div className="w-8 h-8 border-4 border-slate-100 border-t-slate-400 rounded-full animate-spin"></div>
              </div>
            ) : (
              <canvas ref={trendChartRef}></canvas>
            )}
          </div>
        </div>

        {/* Right: Recent Scans */}
        <div className="xl:col-span-8 bg-white rounded-[2rem] p-8 shadow-[0_2px_10px_rgba(0,0,0,0.02)] border border-slate-100 flex flex-col h-full">
          <div className="flex justify-between items-center mb-6">
            <h3 className="text-slate-800 font-medium text-lg">Recent Scans</h3>
            <button className="w-8 h-8 flex items-center justify-center rounded-full bg-slate-50 shadow-sm border border-slate-100 hover:bg-slate-100 transition-colors">
               <SlidersHorizontal size={14} className="text-slate-500" />
            </button>
          </div>

          <style dangerouslySetInnerHTML={{__html: `
            @keyframes slideUpFade {
              from { opacity: 0; transform: translateY(30px); }
              to { opacity: 1; transform: translateY(0); }
            }
            .animate-slide-up-fade {
              animation: slideUpFade 0.7s cubic-bezier(0.16, 1, 0.3, 1) both;
            }
          `}} />

          {isLoading ? (
            <div className="flex-1 flex items-center justify-center min-h-[200px]">
              <div className="w-8 h-8 border-4 border-slate-100 border-t-slate-400 rounded-full animate-spin"></div>
            </div>
          ) : !recentScans || recentScans.length === 0 ? (
            <div className="flex-1 flex items-center justify-center min-h-[200px]">
              <p className="text-slate-400">No scans available.</p>
            </div>
          ) : (
            <div className="grid grid-cols-1 md:grid-cols-3 gap-5">
              {recentScans.map((scan, i) => (
                <div 
                  key={scan.id} 
                  className="animate-slide-up-fade flex flex-col bg-white rounded-3xl p-3 shadow-sm border border-slate-100 hover:shadow-md transition-shadow"
                  style={{ animationDelay: `${i * 150}ms` }}
                >
                  {/* Image container */}
                  <div 
                    className="w-full h-44 relative cursor-pointer overflow-hidden rounded-[1.25rem] bg-slate-100 group"
                    onClick={() => { if (scan.image_url) setFullscreenImage(scan.image_url); }}
                  >
                    {scan.image_url ? (
                      <img src={scan.image_url} alt="Scan Evidence" className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500" />
                    ) : (
                      <div className="flex flex-col items-center justify-center h-full opacity-40">
                        <FlaskConical size={32} className="text-slate-400" />
                      </div>
                    )}
                    
                    {/* Floating Badge */}
                    <div className="absolute top-3 left-3 z-10">
                      {scan.presumptive_result?.toLowerCase() === 'positive' && (
                        <span className="bg-gradient-to-r from-orange-100/90 to-red-100/90 backdrop-blur-sm text-red-600 px-3.5 py-1.5 rounded-full text-[11px] font-bold shadow-sm border border-white/50 inline-block">
                          Alert
                        </span>
                      )}
                      {scan.presumptive_result?.toLowerCase() === 'negative' && (
                        <span className="bg-gradient-to-r from-emerald-50/90 to-green-100/90 backdrop-blur-sm text-emerald-600 px-3.5 py-1.5 rounded-full text-[11px] font-bold shadow-sm border border-white/50 inline-block">
                          Clear
                        </span>
                      )}
                    </div>
                  </div>

                  {/* Card Content */}
                  <div className="p-3 pt-5 flex flex-col flex-1">
                    <h4 className="text-[17px] font-bold text-slate-900 capitalize truncate mb-1">
                      {scan.presumptive_result?.replace(/_/g, ' ') || 'Unknown'}
                    </h4>
                    
                    <p className="text-xs text-slate-400 truncate mb-6">
                      {new Date(scan.created_at).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' })} • {scan.operator_id}
                    </p>
                    
                    <div className="flex items-center justify-between mt-auto">
                      <span className="text-[15px] font-bold text-slate-800 tracking-tight">
                        ID: {scan.id.split('-')[0]}
                      </span>
                      
                      <Link href={`/case-logs/${scan.id}`} className="flex-shrink-0 bg-[#1e2329] hover:bg-black text-white px-4 py-2 rounded-full text-xs font-medium transition-colors flex items-center gap-1.5">
                        Explore <ArrowUpRight size={14} className="text-slate-400" />
                      </Link>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Bottom Row */}
        <div className="animate-slide-up-fade xl:col-span-5 bg-[#f6f7fb] rounded-[2.5rem] p-6 shadow-[0_4px_20px_rgba(0,0,0,0.03)] border border-slate-100/50 flex flex-col relative min-h-[340px]" style={{ animationDelay: '150ms' }}>
          {/* Header */}
          <div className="flex justify-center items-center mb-6">
            <h3 className="text-slate-900 font-bold text-[22px] tracking-tight">Detection Rate</h3>
          </div>

          {isLoading ? (
            <div className="flex-1 flex items-center justify-center min-h-[200px]">
              <div className="w-8 h-8 border-4 border-slate-100 border-t-slate-400 rounded-full animate-spin"></div>
            </div>
          ) : (
            <div className="flex-1 flex flex-row items-center justify-center gap-12 pt-2 pb-4">
            {/* Left Side: SVG Doughnut Chart Area */}
            <div className="relative w-56 h-56 flex items-center justify-center flex-shrink-0">
              <svg viewBox="0 0 100 100" className="w-full h-full -rotate-90 overflow-visible">
                <defs>
                  <pattern id="stripes" width="4" height="4" patternTransform="rotate(45)" patternUnits="userSpaceOnUse">
                    <line x1="0" y1="0" x2="0" y2="4" stroke="#9ca3af" strokeWidth="1.5" />
                  </pattern>
                  <filter id="pinkShadow" x="-20%" y="-20%" width="140%" height="140%">
                    <feDropShadow dx="3" dy="4" stdDeviation="4" floodOpacity="0.4" floodColor="#f472b6" />
                  </filter>
                  <filter id="greenShadow" x="-20%" y="-20%" width="140%" height="140%">
                    <feDropShadow dx="0" dy="2" stdDeviation="2" floodOpacity="0.2" floodColor="#34d399" />
                  </filter>
                  <filter id="blueShadow" x="-20%" y="-20%" width="140%" height="140%">
                    <feDropShadow dx="3" dy="4" stdDeviation="4" floodOpacity="0.3" floodColor="#60a5fa" />
                  </filter>
                </defs>

                {/* Other (Striped) */}
                {otherRatio > 0 && <circle cx="50" cy="50" r="38" fill="none" stroke="url(#stripes)" strokeWidth="14" strokeLinecap="round"
                  {...getSegmentProps(0, otherRatio)} />}

                {/* Meth (Blue) */}
                {methRatio > 0 && <circle cx="50" cy="50" r="38" fill="none" stroke="#60a5fa" strokeWidth="14" strokeLinecap="round" filter="url(#blueShadow)"
                  {...getSegmentProps(otherRatio, methRatio)} />}

                {/* Cocaine (Green) */}
                {cocaineRatio > 0 && <circle cx="50" cy="50" r="38" fill="none" stroke="#34d399" strokeWidth="14" strokeLinecap="round" filter="url(#greenShadow)"
                  {...getSegmentProps(otherRatio + methRatio, cocaineRatio)} />}

                {/* Opioids (Pink) */}
                {opioidsRatio > 0 && <circle cx="50" cy="50" r="38" fill="none" stroke="#fb7185" strokeWidth="14" strokeLinecap="round" filter="url(#pinkShadow)"
                  {...getSegmentProps(otherRatio + methRatio + cocaineRatio, opioidsRatio)} />}
              </svg>

              {/* Center Labels */}
              <div className="absolute inset-0 flex flex-col items-center justify-center pointer-events-none mt-1">
                <span className="text-[48px] font-medium text-slate-800 tracking-tighter leading-none">{totalPositives}</span>
                <span className="text-[11px] text-slate-500 font-medium border border-slate-200 bg-[#f6f7fb] px-3 py-1 rounded-[10px] mt-2 shadow-sm">Scans</span>
              </div>

              {/* Floating Percentage Pills */}
              {otherRatio > 0 && (
                <div className="absolute bg-white/90 backdrop-blur-sm px-2.5 py-1 rounded-[10px] shadow-sm text-[12px] font-bold text-slate-700 border border-slate-100 z-10"
                  style={getPillStyle(0, otherRatio)}>
                  {(otherRatio * 100).toFixed(0)}%
                </div>
              )}
              {methRatio > 0 && (
                <div className="absolute bg-white/90 backdrop-blur-sm px-2.5 py-1 rounded-[10px] shadow-sm text-[12px] font-bold text-slate-700 border border-slate-100 z-10"
                  style={getPillStyle(otherRatio, methRatio)}>
                  {(methRatio * 100).toFixed(0)}%
                </div>
              )}
              {cocaineRatio > 0 && (
                <div className="absolute bg-white/90 backdrop-blur-sm px-2.5 py-1 rounded-[10px] shadow-sm text-[12px] font-bold text-slate-700 border border-slate-100 z-10"
                  style={getPillStyle(otherRatio + methRatio, cocaineRatio)}>
                  {(cocaineRatio * 100).toFixed(0)}%
                </div>
              )}
              {opioidsRatio > 0 && (
                <div className="absolute bg-white/90 backdrop-blur-sm px-2.5 py-1 rounded-[10px] shadow-sm text-[12px] font-bold text-slate-700 border border-slate-100 z-10"
                  style={getPillStyle(otherRatio + methRatio + cocaineRatio, opioidsRatio)}>
                  {(opioidsRatio * 100).toFixed(0)}%
                </div>
              )}
            </div>

            {/* Right Side: Vertical Legend */}
            <div className="flex flex-col items-start justify-center gap-6 w-1/2">
              <div className="flex flex-col w-full">
                <div className="flex items-center gap-2 mb-1">
                  <span className="w-5 h-5 rounded-full bg-[#fb7185] flex justify-center items-center shadow-sm"></span>
                  <span className="text-sm font-medium text-slate-500 uppercase tracking-wider text-[11px]">Opioids</span>
                  <div className="flex-1 border-t border-dashed border-slate-200 mx-2"></div>
                  <div className="text-[22px] font-bold text-slate-800 leading-none">{totalPositives > 0 ? ((substanceData[2] / totalPositives) * 100).toFixed(0) : 0}%</div>
                </div>
              </div>

              <div className="flex flex-col w-full">
                <div className="flex items-center gap-2 mb-1">
                  <span className="w-5 h-5 rounded-full bg-[#60a5fa] flex justify-center items-center shadow-sm"></span>
                  <span className="text-sm font-medium text-slate-500 uppercase tracking-wider text-[11px]">Meth</span>
                  <div className="flex-1 border-t border-dashed border-slate-200 mx-2"></div>
                  <div className="text-[22px] font-bold text-slate-800 leading-none">{totalPositives > 0 ? ((substanceData[0] / totalPositives) * 100).toFixed(0) : 0}%</div>
                </div>
              </div>

              <div className="flex flex-col w-full">
                <div className="flex items-center gap-2 mb-1">
                  <span className="w-5 h-5 rounded-full bg-[#34d399] flex justify-center items-center shadow-sm"></span>
                  <span className="text-sm font-medium text-slate-500 uppercase tracking-wider text-[11px]">Cocaine</span>
                  <div className="flex-1 border-t border-dashed border-slate-200 mx-2"></div>
                  <div className="text-[22px] font-bold text-slate-800 leading-none">{totalPositives > 0 ? ((substanceData[1] / totalPositives) * 100).toFixed(0) : 0}%</div>
                </div>
              </div>

              <div className="flex flex-col w-full">
                <div className="flex items-center gap-2 mb-1">
                  <span className="w-5 h-5 rounded-full bg-slate-200 flex justify-center items-center shadow-sm overflow-hidden relative">
                    <div className="absolute inset-0" style={{ backgroundImage: 'repeating-linear-gradient(45deg, transparent, transparent 2px, rgba(156,163,175,0.5) 2px, rgba(156,163,175,0.5) 4px)' }}></div>
                  </span>
                  <span className="text-sm font-medium text-slate-500 uppercase tracking-wider text-[11px]">Other</span>
                  <div className="flex-1 border-t border-dashed border-slate-200 mx-2"></div>
                  <div className="text-[22px] font-bold text-slate-800 leading-none">{totalPositives > 0 ? (((substanceData[3] + substanceData[4]) / totalPositives) * 100).toFixed(0) : 0}%</div>
                </div>
              </div>
            </div>
          </div>
          )}
        </div>
        <div className="animate-slide-up-fade xl:col-span-7 bg-[#f6f7fb] rounded-[2.5rem] p-8 shadow-[0_4px_20px_rgba(0,0,0,0.02)] border border-slate-100/50 flex flex-col relative min-h-[340px]" style={{ animationDelay: '250ms' }}>
          <div className="flex justify-between items-center mb-6">
            <h3 className="text-slate-900 font-bold text-[22px] tracking-tight">Lead Performing Officers</h3>
            <button className="w-8 h-8 flex items-center justify-center rounded-full bg-white shadow-sm border border-slate-100 hover:bg-slate-50 transition-colors">
               <MoreVertical size={16} className="text-slate-400" />
            </button>
          </div>

          <div className="flex flex-col gap-4 flex-1">
            {/* Officer 1 */}
            <div className="bg-white rounded-[1.5rem] p-5 border border-slate-100 shadow-sm hover:shadow-md transition-all flex flex-col gap-5">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-3.5">
                  <div className="w-10 h-10 rounded-full bg-slate-200 overflow-hidden shadow-sm">
                    <img src="https://i.pravatar.cc/150?img=47" alt="Priya Sharma" className="w-full h-full object-cover" />
                  </div>
                  <div className="flex flex-col">
                    <div className="flex items-center gap-2.5">
                      <span className="font-bold text-slate-800 text-[15px]">Priya Sharma</span>
                      <span className="bg-orange-50 text-orange-600 px-2 py-0.5 rounded-md text-[10px] font-bold flex items-center gap-1 border border-orange-100/50">
                        🏆 Top
                      </span>
                    </div>
                  </div>
                </div>
                <span className="font-bold text-slate-900 text-[15px]">1,204 Scans</span>
              </div>
              
              {/* Capsule Progress Bar */}
              <div className="flex items-center justify-between gap-1 w-full h-6">
                {[...Array(28)].map((_, i) => (
                  <div key={i} className={`flex-1 h-full rounded-sm ${i < 22 ? 'bg-emerald-400' : 'bg-slate-100'}`}></div>
                ))}
              </div>
              
              {/* Legend */}
              <div className="flex items-center justify-between border-t border-slate-50 pt-3 mt-1">
                <div className="flex items-center gap-4 text-xs font-semibold text-slate-500">
                  <span className="flex items-center gap-1.5"><div className="w-2 h-2 rounded-full bg-emerald-400"></div> Positive</span>
                  <span className="flex items-center gap-1.5"><div className="w-2 h-2 rounded-full bg-slate-200"></div> Negative</span>
                </div>
                <div className="flex items-center gap-4 text-xs font-bold text-slate-400">
                  <span className="flex items-center gap-1.5"><ShieldCheck size={14} className="text-slate-300" /> 12</span>
                  <span className="flex items-center gap-1.5"><FlaskConical size={14} className="text-slate-300" /> 16</span>
                </div>
              </div>
            </div>
            
            {/* Officer 2 */}
            <div className="bg-white rounded-[1.5rem] p-5 border border-slate-100 shadow-sm hover:shadow-md transition-all flex flex-col gap-5">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-3.5">
                  <div className="w-10 h-10 rounded-full bg-slate-200 overflow-hidden shadow-sm">
                    <img src="/atharva-pfp.png" alt="Atharva Koranne" className="w-full h-full object-cover object-top scale-125 translate-y-1" />
                  </div>
                  <div className="flex items-center gap-2">
                    <span className="font-bold text-slate-800 text-[15px]">Atharva Koranne</span>
                  </div>
                </div>
                <span className="font-bold text-slate-900 text-[15px]">100 Scans</span>
              </div>
              
              {/* Capsule Progress Bar */}
              <div className="flex items-center justify-between gap-1 w-full h-6">
                {[...Array(28)].map((_, i) => (
                  <div key={i} className={`flex-1 h-full rounded-sm ${i < 3 ? 'bg-blue-500' : 'bg-slate-100'}`}></div>
                ))}
              </div>
              
              {/* Legend */}
              <div className="flex items-center justify-between border-t border-slate-50 pt-3 mt-1">
                <div className="flex items-center gap-4 text-xs font-semibold text-slate-500">
                  <span className="flex items-center gap-1.5"><div className="w-2 h-2 rounded-full bg-blue-500"></div> Positive</span>
                  <span className="flex items-center gap-1.5"><div className="w-2 h-2 rounded-full bg-slate-200"></div> Negative</span>
                </div>
                <div className="flex items-center gap-4 text-xs font-bold text-slate-400">
                  <span className="flex items-center gap-1.5"><ShieldCheck size={14} className="text-slate-300" /> 2</span>
                  <span className="flex items-center gap-1.5"><FlaskConical size={14} className="text-slate-300" /> 1</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      {/* Fullscreen Image Modal */}
      {fullscreenImage && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-black/80 backdrop-blur-sm p-8 cursor-zoom-out"
          onClick={() => setFullscreenImage(null)}
        >
          <img
            src={fullscreenImage}
            alt="Fullscreen Evidence"
            className="max-w-full max-h-full object-contain rounded-lg shadow-2xl cursor-default"
            onClick={(e) => e.stopPropagation()}
          />
        </div>
      )}
    </main>
  );
}
