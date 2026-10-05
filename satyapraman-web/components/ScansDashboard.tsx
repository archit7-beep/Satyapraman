"use client";

import React, { useEffect, useRef, useState } from "react";
import Chart from "chart.js/auto";
import {
  Microscope, Search, Bell, ClipboardList, FlaskConical, ShieldCheck,
  Timer, MoreVertical, TrendingUp, TrendingDown, Lock, ChevronDown,
  ArrowRight, AlertCircle, FileSignature
} from "lucide-react";
import { supabase } from "@/lib/supabase";
import AppLayout from "@/components/AppLayout";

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
    const text1 = chart.config.options?.plugins?.centerText?.text || "0.0%";
    const textX1 = Math.round((width - ctx.measureText(text1).width) / 2);
    const textY1 = height / 2 - 12;
    ctx.fillText(text1, textX1, textY1);

    // Label text
    const fontSize2 = (height / 180).toFixed(2);
    ctx.font = `500 ${fontSize2}em Inter, sans-serif`;
    ctx.fillStyle = "#6b7280";
    const text2 = "Presumptive";
    const textX2 = Math.round((width - ctx.measureText(text2).width) / 2);
    const textY2 = height / 2 + 10;
    ctx.fillText(text2, textX2, textY2);

    const text3 = "Positive";
    const textX3 = Math.round((width - ctx.measureText(text3).width) / 2);
    const textY3 = height / 2 + 26;
    ctx.fillText(text3, textX3, textY3);

    ctx.save();
  }
};

Chart.register(centerTextPlugin);
Chart.defaults.font.family = 'Inter, sans-serif';
Chart.defaults.color = '#9ca3af';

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

  useEffect(() => {
    const fetchStats = async () => {
      const { data, error } = await supabase.from('scans').select('created_at, presumptive_result');
      if (data) {
        setTotalTests(data.length);

        let meth = 0, cocaine = 0, opioids = 0, cathinones = 0, other = 0;
        let positives = 0;
        let negatives = 0;
        let inconclusive = 0;

        // Setup last 6 months buckets
        const months: { key: string, label: string, total: number, pos: number }[] = [];
        const monthNames = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];
        const now = new Date();
        for (let i = 5; i >= 0; i--) {
          const d = new Date(now.getFullYear(), now.getMonth() - i, 1);
          months.push({ key: `${d.getFullYear()}-${d.getMonth()}`, label: monthNames[d.getMonth()], total: 0, pos: 0 });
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
            const key = `${date.getFullYear()}-${date.getMonth()}`;
            const bucket = months.find(m => m.key === key);
            if (bucket) {
              bucket.total++;
              if (!isNegative) bucket.pos++;
            }
          }
        });

        setSubstanceData([meth, cocaine, opioids, cathinones, other]);
        setTrendLabels(months.map(m => m.label));
        setTrendTotal(months.map(m => m.total));
        setTrendPositive(months.map(m => m.pos));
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
        const gradientBlue = trendCtx.createLinearGradient(0, 0, 0, 300);
        gradientBlue.addColorStop(0, 'rgba(65, 90, 141, 0.25)');
        gradientBlue.addColorStop(1, 'rgba(65, 90, 141, 0.0)');

        const gradientOrange = trendCtx.createLinearGradient(0, 0, 0, 300);
        gradientOrange.addColorStop(0, 'rgba(247, 148, 168, 0.25)');
        gradientOrange.addColorStop(1, 'rgba(247, 148, 168, 0.0)');

        trendChartInstance = new Chart(trendCtx, {
          type: 'line',
          data: {
            labels: trendLabels.length ? trendLabels : ['Apr', 'May', 'Jun', 'July', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec', 'Jan'],
            datasets: [
              {
                label: 'Total Tests',
                data: trendTotal.length ? trendTotal : [190, 180, 250, 205, 170, 220, 245, 290, 295, 280],
                borderColor: '#415A8D',
                backgroundColor: gradientBlue,
                borderWidth: 2,
                tension: 0.4,
                fill: true,
                pointBackgroundColor: '#ffffff',
                pointBorderColor: '#415A8D',
                pointBorderWidth: 2,
                pointRadius: 0,
                pointHoverRadius: 5
              },
              {
                label: 'Positive Results',
                data: trendPositive.length ? trendPositive : [45, 35, 80, 50, 30, 45, 55, 75, 95, 85],
                borderColor: '#F794A8',
                backgroundColor: gradientOrange,
                borderWidth: 2,
                tension: 0.4,
                fill: true,
                pointBackgroundColor: '#ffffff',
                pointBorderColor: '#F794A8',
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
            labels: ['Methamphetamine', 'Cocaine', 'Opioids', 'Synthetic Cathinones', 'Other'],
            datasets: [{
              data: totalPositives > 0 ? substanceData : [0, 0, 0, 0, 1], // fallback if 0
              backgroundColor: ['#415A8D', '#74BFE5', '#F794A8', '#FFF3D8', '#cbd5e1'],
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
  const dTotal = Math.max(1, totalTests);
  const incRatio = inconclusiveCount / dTotal;
  const negRatio = negativeCount / dTotal;
  const posRatio = positiveCount / dTotal;
  const CIRC = 2 * Math.PI * 38; // 238.761
  const STROKE = 14;
  const GAP = 6;

  const getSegmentProps = (startRatio: number, ratio: number) => {
    const arcLen = ratio * CIRC;
    let drawLen = arcLen - STROKE - GAP;
    let offset = 0;
    
    if (drawLen < 0) {
        drawLen = 0.001; // tiny dot
        offset = startRatio * CIRC + arcLen/2 - drawLen/2;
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
    const rPill = 58;
    const x = 50 + rPill * Math.cos(angle);
    const y = 50 + rPill * Math.sin(angle);
    return { left: `${x}%`, top: `${y}%`, transform: 'translate(-50%, -50%)' };
  };

  return (
    <main className="flex-1 px-4 md:px-8 lg:px-12 flex flex-col w-full max-w-[2200px] mx-auto pb-6">

      {/* MAIN GRID */}
      <div className="grid grid-cols-1 xl:grid-cols-12 gap-6 pt-2 flex-1">

        {/* Left: National Pipeline (Like "Revenue" in screenshot) */}
        <div className="xl:col-span-4 bg-white rounded-[2rem] p-8 shadow-[0_2px_10px_rgba(0,0,0,0.02)] border border-slate-100 flex flex-col relative overflow-hidden">
          <div className="flex justify-between items-start mb-6 relative z-10">
            <h3 className="text-slate-800 font-medium text-lg">Total Cases Pipeline</h3>
            <div className="w-8 h-8 rounded-full bg-slate-50 flex items-center justify-center border border-slate-100 cursor-pointer">
              <MoreVertical size={16} className="text-slate-400" />
            </div>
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

        {/* Right: Substances Overview (Like "Property Overview" in screenshot) */}
        <div className="xl:col-span-8 bg-white rounded-[2rem] p-8 shadow-[0_2px_10px_rgba(0,0,0,0.02)] border border-slate-100 flex flex-col">
          <div className="flex justify-between items-center mb-6">
            <h3 className="text-slate-800 font-medium text-lg">Substance Overview</h3>
            <div className="w-8 h-8 rounded-full bg-slate-50 flex items-center justify-center border border-slate-100 cursor-pointer">
              <TrendingUp size={16} className="text-slate-400" />
            </div>
          </div>
          <div className="grid grid-cols-1 md:grid-cols-4 gap-4 h-full">
            {/* Meth */}
            <div className="bg-slate-50/50 rounded-[1.5rem] p-4 border border-slate-100 flex flex-col relative overflow-hidden group hover:border-slate-200 transition-colors">
              <div className="absolute top-4 left-4 bg-orange-100/80 text-orange-600 px-2 py-1 rounded-md text-[10px] font-bold backdrop-blur-sm z-10">High Alert</div>
              <div className="h-20 w-full bg-slate-200 rounded-xl mb-4 overflow-hidden relative">
                <div className="absolute inset-0 bg-gradient-to-t from-black/20 to-transparent"></div>
                <div className="w-full h-full bg-[#f8fafc] flex items-center justify-center">
                  <FlaskConical className="text-slate-300" size={32} />
                </div>
              </div>
              <h4 className="text-slate-800 font-bold text-sm">Methamphetamine</h4>
              <p className="text-xs text-slate-500 mt-1 flex-1">Synthetic Stimulant</p>
              <div className="flex justify-between items-center mt-4">
                <p className="text-lg font-bold text-slate-900">{methPct}</p>
                <button className="bg-slate-900 text-white px-3 py-1.5 rounded-full text-[10px] font-bold flex items-center gap-1 hover:bg-slate-800">
                  Explore <ArrowRight size={10} />
                </button>
              </div>
            </div>

            {/* Cocaine */}
            <div className="bg-slate-50/50 rounded-[1.5rem] p-4 border border-slate-100 flex flex-col relative overflow-hidden group hover:border-slate-200 transition-colors">
              <div className="absolute top-4 left-4 bg-orange-100/80 text-orange-600 px-2 py-1 rounded-md text-[10px] font-bold backdrop-blur-sm z-10">High Alert</div>
              <div className="h-20 w-full bg-slate-200 rounded-xl mb-4 overflow-hidden relative">
                <div className="absolute inset-0 bg-gradient-to-t from-black/20 to-transparent"></div>
                <div className="w-full h-full bg-[#f8fafc] flex items-center justify-center">
                  <FlaskConical className="text-slate-300" size={32} />
                </div>
              </div>
              <h4 className="text-slate-800 font-bold text-sm">Cocaine</h4>
              <p className="text-xs text-slate-500 mt-1 flex-1">Tropane Alkaloid</p>
              <div className="flex justify-between items-center mt-4">
                <p className="text-lg font-bold text-slate-900">{cocainePct}</p>
                <button className="bg-slate-900 text-white px-3 py-1.5 rounded-full text-[10px] font-bold flex items-center gap-1 hover:bg-slate-800">
                  Explore <ArrowRight size={10} />
                </button>
              </div>
            </div>

            {/* Opioids */}
            <div className="bg-slate-50/50 rounded-[1.5rem] p-4 border border-slate-100 flex flex-col relative overflow-hidden group hover:border-slate-200 transition-colors">
              <div className="absolute top-4 left-4 bg-emerald-100/80 text-emerald-600 px-2 py-1 rounded-md text-[10px] font-bold backdrop-blur-sm z-10">Stable</div>
              <div className="h-20 w-full bg-slate-200 rounded-xl mb-4 overflow-hidden relative">
                <div className="absolute inset-0 bg-gradient-to-t from-black/20 to-transparent"></div>
                <div className="w-full h-full bg-[#f8fafc] flex items-center justify-center">
                  <FlaskConical className="text-slate-300" size={32} />
                </div>
              </div>
              <h4 className="text-slate-800 font-bold text-sm">Opioids</h4>
              <p className="text-xs text-slate-500 mt-1 flex-1">Narcotic Analgesic</p>
              <div className="flex justify-between items-center mt-4">
                <p className="text-lg font-bold text-slate-900">{opioidsPct}</p>
                <button className="bg-slate-900 text-white px-3 py-1.5 rounded-full text-[10px] font-bold flex items-center gap-1 hover:bg-slate-800">
                  Explore <ArrowRight size={10} />
                </button>
              </div>
            </div>

            {/* Cathinones */}
            <div className="bg-slate-50/50 rounded-[1.5rem] p-4 border border-slate-100 flex flex-col relative overflow-hidden group hover:border-slate-200 transition-colors">
              <div className="absolute top-4 left-4 bg-indigo-100/80 text-indigo-600 px-2 py-1 rounded-md text-[10px] font-bold backdrop-blur-sm z-10">Trending</div>
              <div className="h-20 w-full bg-slate-200 rounded-xl mb-4 overflow-hidden relative">
                <div className="absolute inset-0 bg-gradient-to-t from-black/20 to-transparent"></div>
                <div className="w-full h-full bg-[#f8fafc] flex items-center justify-center">
                  <FlaskConical className="text-slate-300" size={32} />
                </div>
              </div>
              <h4 className="text-slate-800 font-bold text-sm">Cathinones</h4>
              <p className="text-xs text-slate-500 mt-1 flex-1">Substituted Cathinone</p>
              <div className="flex justify-between items-center mt-4">
                <p className="text-lg font-bold text-slate-900">{cathinonesPct}</p>
                <button className="bg-slate-900 text-white px-3 py-1.5 rounded-full text-[10px] font-bold flex items-center gap-1 hover:bg-slate-800">
                  Explore <ArrowRight size={10} />
                </button>
              </div>
            </div>
          </div>
        </div>

        {/* Bottom Row */}
        <div className="xl:col-span-5 bg-[#f6f7fb] rounded-[2.5rem] p-6 shadow-[0_4px_20px_rgba(0,0,0,0.03)] border border-slate-100/50 flex flex-col relative min-h-[340px]">
          {/* Header */}
          <div className="flex justify-between items-center mb-6">
            <h3 className="text-slate-900 font-bold text-[22px] tracking-tight">Detection Rate</h3>
            <div className="w-9 h-9 rounded-full bg-white shadow-sm flex items-center justify-center cursor-pointer border border-slate-50">
              <span className="text-slate-400 font-bold leading-none mb-1">...</span>
            </div>
          </div>

          <div className="flex-1 flex flex-col items-center justify-center gap-8 pt-2">

            {/* SVG Doughnut Chart Area */}
            <div className="relative w-48 h-48 flex items-center justify-center">
              <svg viewBox="0 0 100 100" className="w-full h-full -rotate-90 overflow-visible">
                <defs>
                  <pattern id="stripes" width="4" height="4" patternTransform="rotate(45)" patternUnits="userSpaceOnUse">
                    <line x1="0" y1="0" x2="0" y2="4" stroke="#9ca3af" strokeWidth="1.5" />
                  </pattern>
                  <filter id="pinkShadow" x="-20%" y="-20%" width="140%" height="140%">
                    <feDropShadow dx="3" dy="4" stdDeviation="4" floodOpacity="0.4" floodColor="#f472b6" />
                  </filter>
                  <filter id="greenShadow" x="-20%" y="-20%" width="140%" height="140%">
                    <feDropShadow dx="0" dy="2" stdDeviation="2" floodOpacity="0.2" floodColor="#2dd4bf" />
                  </filter>
                </defs>

                {/* Inconclusive (Striped) */}
                {incRatio > 0 && <circle cx="50" cy="50" r="38" fill="none" stroke="url(#stripes)" strokeWidth="14" strokeLinecap="round"
                  {...getSegmentProps(0, incRatio)} />}

                {/* Negative (Green) */}
                {negRatio > 0 && <circle cx="50" cy="50" r="38" fill="none" stroke="#34d399" strokeWidth="14" strokeLinecap="round" filter="url(#greenShadow)"
                  {...getSegmentProps(incRatio, negRatio)} />}

                {/* Positive (Pink) */}
                {posRatio > 0 && <circle cx="50" cy="50" r="38" fill="none" stroke="#fb7185" strokeWidth="14" strokeLinecap="round" filter="url(#pinkShadow)"
                  {...getSegmentProps(incRatio + negRatio, posRatio)} />}
              </svg>

              {/* Center Labels */}
              <div className="absolute inset-0 flex flex-col items-center justify-center pointer-events-none mt-1">
                <span className="text-[44px] font-medium text-slate-800 tracking-tighter leading-none">{totalTests}</span>
                <span className="text-[10px] text-slate-500 font-medium border border-slate-200 bg-[#f6f7fb] px-3 py-1 rounded-full mt-2">Scans</span>
              </div>

              {/* Floating Percentage Pills */}
              {incRatio > 0 && (
                <div className="absolute bg-white/90 backdrop-blur-sm px-2.5 py-1 rounded-full shadow-sm text-[11px] font-bold text-slate-700 border border-slate-100 z-10"
                  style={getPillStyle(0, incRatio)}>
                  {(incRatio * 100).toFixed(0)}%
                </div>
              )}
              {negRatio > 0 && (
                <div className="absolute bg-white/90 backdrop-blur-sm px-2.5 py-1 rounded-full shadow-sm text-[11px] font-bold text-slate-700 border border-slate-100 z-10"
                  style={getPillStyle(incRatio, negRatio)}>
                  {(negRatio * 100).toFixed(0)}%
                </div>
              )}
              {posRatio > 0 && (
                <div className="absolute bg-white/90 backdrop-blur-sm px-2.5 py-1 rounded-full shadow-sm text-[11px] font-bold text-slate-700 border border-slate-100 z-10"
                  style={getPillStyle(incRatio + negRatio, posRatio)}>
                  {(posRatio * 100).toFixed(0)}%
                </div>
              )}
            </div>

            {/* Legend */}
            <div className="flex flex-row items-start justify-center gap-10 w-full px-4">
              {/* Positive */}
              <div className="flex flex-col">
                <div className="flex items-center gap-2 mb-1">
                  <span className="w-5 h-5 rounded-full bg-[#fb7185] flex justify-center items-center shadow-sm">
                    <svg className="w-2.5 h-2.5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="3" d="M12 4v16m8-8H4" /></svg>
                  </span>
                  <span className="text-sm font-medium text-slate-500">Positive</span>
                </div>
                <div className="text-[26px] font-medium text-slate-800 leading-none">{totalTests > 0 ? ((positiveCount / totalTests) * 100).toFixed(0) : 0}%</div>
                
                {/* Positive Drug Breakdown */}
                {totalPositives > 0 && (
                    <div className="mt-2 flex flex-col gap-1.5">
                        {substanceData[0] > 0 && <div className="flex items-center text-[11px] bg-white border border-slate-100 rounded-md px-2 py-1 shadow-sm"><span className="w-1.5 h-1.5 rounded-full bg-[#415A8D] mr-2"></span><span className="text-slate-500 font-medium flex-1">Meth</span><span className="text-slate-800 font-bold">{((substanceData[0]/totalPositives)*100).toFixed(0)}%</span></div>}
                        {substanceData[1] > 0 && <div className="flex items-center text-[11px] bg-white border border-slate-100 rounded-md px-2 py-1 shadow-sm"><span className="w-1.5 h-1.5 rounded-full bg-[#74BFE5] mr-2"></span><span className="text-slate-500 font-medium flex-1">Cocaine</span><span className="text-slate-800 font-bold">{((substanceData[1]/totalPositives)*100).toFixed(0)}%</span></div>}
                        {substanceData[2] > 0 && <div className="flex items-center text-[11px] bg-white border border-slate-100 rounded-md px-2 py-1 shadow-sm"><span className="w-1.5 h-1.5 rounded-full bg-[#F794A8] mr-2"></span><span className="text-slate-500 font-medium flex-1">Opioids</span><span className="text-slate-800 font-bold">{((substanceData[2]/totalPositives)*100).toFixed(0)}%</span></div>}
                        {substanceData[3] > 0 && <div className="flex items-center text-[11px] bg-white border border-slate-100 rounded-md px-2 py-1 shadow-sm"><span className="w-1.5 h-1.5 rounded-full bg-[#f59e0b] mr-2"></span><span className="text-slate-500 font-medium flex-1">Cathinones</span><span className="text-slate-800 font-bold">{((substanceData[3]/totalPositives)*100).toFixed(0)}%</span></div>}
                        {substanceData[4] > 0 && <div className="flex items-center text-[11px] bg-white border border-slate-100 rounded-md px-2 py-1 shadow-sm"><span className="w-1.5 h-1.5 rounded-full bg-slate-300 mr-2"></span><span className="text-slate-500 font-medium flex-1">Other</span><span className="text-slate-800 font-bold">{((substanceData[4]/totalPositives)*100).toFixed(0)}%</span></div>}
                    </div>
                )}
              </div>

              {/* Negative */}
              <div className="flex flex-col">
                <div className="flex items-center gap-2 mb-1">
                  <span className="w-5 h-5 rounded-full bg-[#34d399] flex justify-center items-center shadow-sm">
                    <svg className="w-2.5 h-2.5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="3" d="M20 12H4" /></svg>
                  </span>
                  <span className="text-sm font-medium text-slate-500">Negative</span>
                </div>
                <div className="text-[26px] font-medium text-slate-800 leading-none">{totalTests > 0 ? ((negativeCount / totalTests) * 100).toFixed(0) : 0}%</div>
              </div>

              {/* Inconclusive */}
              <div className="flex flex-col">
                <div className="flex items-center gap-2 mb-1">
                  <span className="w-5 h-5 rounded-full bg-slate-400 flex justify-center items-center shadow-sm">
                    <svg className="w-2.5 h-2.5 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="3" d="M8 12h.01M12 12h.01M16 12h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" /></svg>
                  </span>
                  <span className="text-sm font-medium text-slate-500">Inconclusive</span>
                </div>
                <div className="text-[26px] font-medium text-slate-800 leading-none">{totalTests > 0 ? ((inconclusiveCount / totalTests) * 100).toFixed(0) : 0}%</div>
              </div>
            </div>
          </div>
        </div>
        <div className="xl:col-span-7 bg-white rounded-[2.5rem] p-8 shadow-[0_2px_10px_rgba(0,0,0,0.02)] border border-slate-100 flex flex-col justify-between">
          <div>
            <div className="flex justify-between items-center mb-6">
              <h3 className="text-slate-800 font-medium text-lg">Network Coverage</h3>
              <div className="w-8 h-8 rounded-full bg-slate-50 flex items-center justify-center border border-slate-100 cursor-pointer">
                <MoreVertical size={16} className="text-slate-400" />
              </div>
            </div>
          </div>

          <div className="flex items-center justify-between w-full h-full px-4">
            <div className="flex flex-col items-center">
              <div className="w-16 h-16 rounded-full bg-indigo-50 text-indigo-500 flex items-center justify-center mb-3">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" className="w-8 h-8"><path strokeLinecap="round" strokeLinejoin="round" d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z" /></svg>
              </div>
              <span className="text-xl font-bold text-slate-900">4,291</span>
              <span className="text-xs text-slate-500 mt-1">Active Officers</span>
            </div>

            <div className="w-px h-16 bg-slate-100"></div>

            <div className="flex flex-col items-center">
              <div className="w-16 h-16 rounded-full bg-emerald-50 text-emerald-500 flex items-center justify-center mb-3">
                <ShieldCheck size={32} />
              </div>
              <span className="text-xl font-bold text-slate-900">12,482</span>
              <span className="text-xs text-slate-500 mt-1">Verified Scans</span>
            </div>

            <div className="w-px h-16 bg-slate-100"></div>

            <div className="flex flex-col items-center">
              <div className="w-16 h-16 rounded-full bg-orange-50 text-orange-500 flex items-center justify-center mb-3">
                <AlertCircle size={32} />
              </div>
              <span className="text-xl font-bold text-slate-900">1.8%</span>
              <span className="text-xs text-slate-500 mt-1">Dispute Rate</span>
            </div>
          </div>
        </div>

      </div>
    </main>
  );
}
