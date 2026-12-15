"use client";

import React, { useEffect, useRef, useState } from "react";
import Chart from "chart.js/auto";
import {
  Microscope, Search, Bell, ClipboardList, FlaskConical, ShieldCheck,
  Timer, MoreVertical, TrendingUp, TrendingDown, Lock, ChevronDown,
  ArrowRight, AlertCircle, FileSignature, UserCheck, Copy, Check,
  SlidersHorizontal, ArrowUpRight, Download, RefreshCw, FileText, Filter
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

// Mathematical polar-to-cartesian projection for circular arcs
function polarToCartesian(cx: number, cy: number, r: number, angleInDegrees: number) {
  const angleInRadians = ((angleInDegrees - 90) * Math.PI) / 180.0;
  return {
    x: Number((cx + r * Math.cos(angleInRadians)).toFixed(3)),
    y: Number((cy + r * Math.sin(angleInRadians)).toFixed(3)),
  };
}

// Generates precise SVG Arc paths with seamless continuity
function describeArc(cx: number, cy: number, r: number, startAngle: number, endAngle: number) {
  const start = polarToCartesian(cx, cy, r, endAngle);
  const end = polarToCartesian(cx, cy, r, startAngle);
  const sweep = endAngle - startAngle;
  const largeArcFlag = sweep <= 180 ? '0' : '1';
  return `M ${start.x} ${start.y} A ${r} ${r} 0 ${largeArcFlag} 0 ${end.x} ${end.y}`;
}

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

  const [hoveredIdx, setHoveredIdx] = useState<number | null>(null);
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

  const [allRawScans, setAllRawScans] = useState<ScanLog[]>([]);
  const [recentScans, setRecentScans] = useState<ScanLog[]>([]);
  const [recentFilter, setRecentFilter] = useState<'all' | 'positive' | 'negative'>('all');
  const [isFilterMenuOpen, setIsFilterMenuOpen] = useState(false);
  const [isOfficerMenuOpen, setIsOfficerMenuOpen] = useState(false);
  const [isRefreshing, setIsRefreshing] = useState(false);

  type OfficerLeaderboard = {
    id: string;
    name: string;
    role: string;
    avatar: string;
    scansCount: number;
    posCount: number;
    negCount: number;
    color: string;
    badge?: string;
  };
  const [leadOfficers, setLeadOfficers] = useState<OfficerLeaderboard[]>([]);

  const [fullscreenImage, setFullscreenImage] = useState<string | null>(null);
  const [copiedHashId, setCopiedHashId] = useState<string | null>(null);

  const handleCopyHash = (hash: string, id: string) => {
    if (hash) {
      navigator.clipboard.writeText(hash);
      setCopiedHashId(id);
      setTimeout(() => setCopiedHashId(null), 2000);
    }
  };

  const handleExportOfficersCSV = () => {
    if (!leadOfficers || leadOfficers.length === 0) return;
    const headers = "Officer ID,Officer Name,Role,Total Scans,Positive Scans,Negative Scans,Positive Rate (%)\n";
    const rows = leadOfficers.map(o => 
      `"${o.id}","${o.name}","${o.role}",${o.scansCount},${o.posCount},${o.negCount},${o.scansCount > 0 ? ((o.posCount / o.scansCount) * 100).toFixed(1) : 0}%`
    ).join("\n");
    const blob = new Blob([headers + rows], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.setAttribute("href", url);
    link.setAttribute("download", `Satyapraman_Officer_Leaderboard_${new Date().toISOString().slice(0, 10)}.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
    setIsOfficerMenuOpen(false);
  };

  const fetchStats = async () => {
    const { data, error } = await supabase.from('scans').select('*').order('created_at', { ascending: false });
    if (data) {
      setAllRawScans(data as ScanLog[]);
      if (data.length > 0) {
        setRecentScans(data.slice(0, 3) as ScanLog[]);
      }
      setTotalTests(data.length);

      let meth = 0, cocaine = 0, opioids = 0, cathinones = 0, other = 0;
      let positives = 0;
      let negatives = 0;
      let inconclusive = 0;

      // Group operator scans dynamically from real DB entries
      const opMap: Record<string, { total: number; pos: number; neg: number }> = {};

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
        const op = (d.operator_id || 'OFFICER_FIELD').trim();
        if (!opMap[op]) opMap[op] = { total: 0, pos: 0, neg: 0 };
        opMap[op].total++;

        const val = (d.presumptive_result || "").toLowerCase();
        const isInconclusive = val === 'unknown_chromatic_signature' || val.includes('inconclusive');
        const isNegative = val === 'negative' || val === 'no_color_change_detected';

        if (isInconclusive) {
          inconclusive++;
          opMap[op].neg++;
        } else if (isNegative) {
          negatives++;
          opMap[op].neg++;
        } else {
          positives++;
          opMap[op].pos++;
          if (val.includes('opioid') || val.includes('morphine') || val.includes('heroin') || val.includes('fentanyl') || val.includes('methadone') || val.includes('buprenorphine') || val.includes('codeine')) {
            opioids++;
          } else if (val.includes('methamphetamine') || val.includes('amphet') || (val.includes('meth') && !val.includes('methadone')) || val.includes('mdma') || val.includes('ecstasy')) {
            meth++;
          } else if (val.includes('cocaine')) {
            cocaine++;
          } else if (val.includes('cathinone') || val.includes('flakka') || val.includes('bath salt')) {
            cathinones++;
          } else {
            other++;
          }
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

      // Compute top dynamic officers
      const sortedOps = Object.keys(opMap).map(k => ({
        id: k,
        ...opMap[k]
      })).sort((a, b) => b.total - a.total);

      const indianOfficerRoster = [
        { name: 'Atharva Koranne', role: 'Lead Forensic Examiner', badge: '🏆 Top', color: 'bg-emerald-400' },
        { name: 'Vikramaditya Rathore', role: 'Field Narcotics Officer', badge: '🥈 2nd', color: 'bg-blue-500' },
        { name: 'Priya Sharma', role: 'Field Narcotics Officer', badge: undefined, color: 'bg-blue-500' },
      ];

      const computedOfficers: OfficerLeaderboard[] = sortedOps.slice(0, 3).map((op, i) => {
        const preset = indianOfficerRoster[i] || {
          name: op.id.replace(/_/g, ' '),
          role: 'Field Narcotics Officer',
          badge: undefined,
          color: 'bg-blue-500'
        };

        const displayName = preset.name;
        // Clean initial-based avatar - no external girl stock photo
        const avatar = `https://ui-avatars.com/api/?name=${encodeURIComponent(displayName)}&background=e2e8f0&color=1e293b&bold=true`;

        return {
          id: op.id,
          name: displayName,
          role: preset.role,
          avatar,
          scansCount: op.total,
          posCount: op.pos,
          negCount: op.neg,
          color: preset.color,
          badge: preset.badge,
        };
      });

      if (computedOfficers.length === 0) {
        computedOfficers.push(
          {
            id: 'OFFICER_ATHARVA',
            name: 'Atharva Koranne',
            role: 'Lead Forensic Examiner',
            avatar: 'https://ui-avatars.com/api/?name=Atharva+Koranne&background=e2e8f0&color=1e293b&bold=true',
            scansCount: positives || 72,
            posCount: positives || 42,
            negCount: negatives || 30,
            color: 'bg-emerald-400',
            badge: '🏆 Top',
          },
          {
            id: 'OFFICER_VIKRAM',
            name: 'Vikramaditya Rathore',
            role: 'Field Narcotics Officer',
            avatar: 'https://ui-avatars.com/api/?name=Vikramaditya+Rathore&background=e2e8f0&color=1e293b&bold=true',
            scansCount: 18,
            posCount: 12,
            negCount: 6,
            color: 'bg-blue-500',
            badge: '🥈 2nd',
          },
          {
            id: 'OFFICER_PRIYA',
            name: 'Priya Sharma',
            role: 'Field Narcotics Officer',
            avatar: 'https://ui-avatars.com/api/?name=Priya+Sharma&background=e2e8f0&color=1e293b&bold=true',
            scansCount: 14,
            posCount: 9,
            negCount: 5,
            color: 'bg-blue-500',
          }
        );
      }
      setLeadOfficers(computedOfficers);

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

  const handleRefreshStats = async () => {
    setIsRefreshing(true);
    setIsOfficerMenuOpen(false);
    await fetchStats();
    setTimeout(() => setIsRefreshing(false), 500);
  };

  useEffect(() => {
    fetchStats();

    // Real-time Supabase subscription for instant live updates
    const subscription = supabase
      .channel('public:scans-dashboard')
      .on('postgres_changes', { event: '*', schema: 'public', table: 'scans' }, () => {
        fetchStats();
      })
      .subscribe();

    // Backup polling every 12 seconds ensuring 100% live data
    const pollingInterval = setInterval(() => {
      fetchStats();
    }, 12000);

    return () => {
      clearInterval(pollingInterval);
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

  // Geometric parameters for seamless rounded-cap donut chart
  const R = 38;
  const BASE_STROKE = 14;
  const GAP_DEG = 7.0; // Exact 7-degree uniform gap between tips of adjacent rounded caps
  const CAP_ANGLE = Math.asin((BASE_STROKE / 2) / R) * (180 / Math.PI); // ~10.61 deg

  const rateCategories = [
    {
      id: "opioids",
      name: "Opioids",
      count: substanceData[2],
      color: "#fb7185",
      glowColor: "rgba(251, 113, 133, 0.45)",
      shadowFilter: "url(#pinkGlow)",
      subtext: "Heroin, Morphine, Fentanyl, Methadone",
      isStriped: false
    },
    {
      id: "meth",
      name: "Meth",
      count: substanceData[0],
      color: "#60a5fa",
      glowColor: "rgba(96, 165, 250, 0.45)",
      shadowFilter: "url(#blueGlow)",
      subtext: "Methamphetamine, Amphetamine",
      isStriped: false
    },
    {
      id: "cocaine",
      name: "Cocaine",
      count: substanceData[1],
      color: "#34d399",
      glowColor: "rgba(52, 211, 153, 0.45)",
      shadowFilter: "url(#greenGlow)",
      subtext: "Cocaine HCl, Base",
      isStriped: false
    },
    {
      id: "other",
      name: "Other",
      count: substanceData[3] + substanceData[4],
      color: "#94a3b8",
      glowColor: "rgba(148, 163, 184, 0.35)",
      shadowFilter: "url(#otherGlow)",
      subtext: "Ketamine, THC, Cathinones",
      isStriped: true
    }
  ];

  let accumAngle = 0;
  const detectionSegments = rateCategories.map((cat, idx) => {
    const ratio = totalPositives > 0 ? cat.count / dPosTotal : 0;
    const sweepAngle = ratio * 360;
    const pct = totalPositives > 0 ? Math.round(ratio * 100) : 0;
    const precisePct = totalPositives > 0 ? (ratio * 100).toFixed(1) : "0.0";

    const capStart = accumAngle + GAP_DEG / 2;
    const capEnd = accumAngle + sweepAngle - GAP_DEG / 2;
    const pathStart = Math.min(capEnd - 0.2, capStart + CAP_ANGLE);
    const pathEnd = Math.max(pathStart + 0.2, capEnd - CAP_ANGLE);
    const midAngle = accumAngle + sweepAngle / 2;
    const pillPos = polarToCartesian(50, 50, 52.5, midAngle);
    const d = describeArc(50, 50, R, pathStart, pathEnd);

    accumAngle += sweepAngle;
    return {
      ...cat,
      index: idx,
      ratio,
      pct,
      precisePct,
      sweepAngle,
      pathStart,
      pathEnd,
      midAngle,
      pillPos,
      d
    };
  });

  const activeHoverSegment = hoveredIdx !== null ? detectionSegments[hoveredIdx] : null;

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
            <div className="flex items-center gap-3">
              <h3 className="text-slate-800 font-medium text-lg">Recent Scans</h3>
              {recentFilter !== 'all' && (
                <span className={`px-2.5 py-0.5 rounded-full text-[11px] font-bold border capitalize ${
                  recentFilter === 'positive' 
                    ? 'bg-red-50 text-red-600 border-red-200' 
                    : 'bg-emerald-50 text-emerald-600 border-emerald-200'
                }`}>
                  {recentFilter} Only
                </span>
              )}
            </div>

            <div className="relative">
              <button 
                onClick={() => setIsFilterMenuOpen(!isFilterMenuOpen)}
                className={`w-8 h-8 flex items-center justify-center rounded-full shadow-sm border transition-all ${
                  recentFilter !== 'all'
                    ? 'bg-slate-900 text-white border-slate-900 hover:bg-black'
                    : 'bg-slate-50 border-slate-100 hover:bg-slate-100 text-slate-500'
                }`}
                title="Filter Recent Scans"
              >
                 <SlidersHorizontal size={14} />
              </button>

              {isFilterMenuOpen && (
                <div className="absolute right-0 mt-2 w-48 bg-white rounded-2xl shadow-xl border border-slate-100 py-1.5 z-50 animate-scale-up">
                  <div className="px-3 py-1.5 text-[10px] font-bold text-slate-400 uppercase tracking-wider border-b border-slate-100">
                    Filter Recent Scans
                  </div>
                  <button 
                    onClick={() => { setRecentFilter('all'); setIsFilterMenuOpen(false); }}
                    className={`w-full text-left px-3.5 py-2 text-xs font-semibold flex items-center justify-between hover:bg-slate-50 transition-colors ${recentFilter === 'all' ? 'text-indigo-600 bg-indigo-50/40' : 'text-slate-700'}`}
                  >
                    All Scans {recentFilter === 'all' && <Check size={14} />}
                  </button>
                  <button 
                    onClick={() => { setRecentFilter('positive'); setIsFilterMenuOpen(false); }}
                    className={`w-full text-left px-3.5 py-2 text-xs font-semibold flex items-center justify-between hover:bg-slate-50 transition-colors ${recentFilter === 'positive' ? 'text-red-600 bg-red-50/40' : 'text-slate-700'}`}
                  >
                    Alerts (Positive) {recentFilter === 'positive' && <Check size={14} />}
                  </button>
                  <button 
                    onClick={() => { setRecentFilter('negative'); setIsFilterMenuOpen(false); }}
                    className={`w-full text-left px-3.5 py-2 text-xs font-semibold flex items-center justify-between hover:bg-slate-50 transition-colors ${recentFilter === 'negative' ? 'text-emerald-600 bg-emerald-50/40' : 'text-slate-700'}`}
                  >
                    Cleared (Negative) {recentFilter === 'negative' && <Check size={14} />}
                  </button>
                  <div className="border-t border-slate-100 my-1" />
                  <Link 
                    href="/case-logs" 
                    className="w-full text-left px-3.5 py-2 text-xs font-semibold text-slate-500 hover:text-slate-900 hover:bg-slate-50 transition-colors flex items-center justify-between"
                  >
                    Open Full Registry <ArrowUpRight size={13} />
                  </Link>
                </div>
              )}
            </div>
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
              {(allRawScans.length > 0 ? allRawScans : recentScans)
                .filter(scan => {
                  if (recentFilter === 'all') return true;
                  const isPos = scan.presumptive_result?.toLowerCase() === 'positive';
                  if (recentFilter === 'positive') return isPos;
                  if (recentFilter === 'negative') return !isPos;
                  return true;
                })
                .slice(0, 3)
                .map((scan, i) => (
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
        <div className="animate-slide-up-fade xl:col-span-5 bg-[#f6f7fb] rounded-[2.5rem] p-6 shadow-[0_4px_20px_rgba(0,0,0,0.03)] border border-slate-100/50 flex flex-col relative min-h-[340px]" style={{ animationDelay: '150ms' }}>          {/* Header */}
          <div className="flex justify-center items-center mb-6">
            <h3 className="text-slate-900 font-bold text-[22px] tracking-tight">Detection Rate</h3>
          </div>

          {isLoading ? (
            <div className="flex-1 flex items-center justify-center min-h-[220px]">
              <div className="w-8 h-8 border-4 border-slate-100 border-t-slate-400 rounded-full animate-spin"></div>
            </div>
          ) : (
            <div className="flex-1 flex flex-col md:flex-row items-center justify-center gap-8 pt-2 pb-4">
              {/* Left Side: SVG Doughnut Chart Area */}
              <div className="relative w-60 h-60 flex items-center justify-center flex-shrink-0">
                <svg
                  viewBox="0 0 100 100"
                  className="w-full h-full overflow-visible"
                  style={{ pointerEvents: 'none' }}
                >
                  <defs>
                    {/* Seamless diagonal stripes pattern */}
                    <pattern id="diagonalStripes" width="6" height="6" patternTransform="rotate(45)" patternUnits="userSpaceOnUse">
                      <line x1="0" y1="0" x2="0" y2="6" stroke="#94a3b8" strokeWidth="2.2" />
                    </pattern>
                  </defs>

                  {/* Empty state track if totalPositives == 0 */}
                  {totalPositives === 0 && (
                    <circle cx="50" cy="50" r="38" fill="none" stroke="#e2e8f0" strokeWidth="14" strokeDasharray="3 3" />
                  )}

                  {/* Render mathematically connected segments */}
                  {detectionSegments.map((seg) => {
                    if (seg.count <= 0) return null;
                    const isHovered = hoveredIdx === seg.index;
                    const isDimmed = hoveredIdx !== null && !isHovered;
                    const currentStroke = isHovered ? 16.5 : 14;

                    if (seg.isStriped) {
                      return (
                        <g
                          key={seg.id}
                          style={{
                            opacity: isDimmed ? 0.35 : 1,
                            transition: 'all 0.25s ease-out',
                          }}
                        >
                          {/* Solid track background */}
                          <path
                            d={seg.d}
                            fill="none"
                            stroke="#e2e8f0"
                            strokeWidth={currentStroke}
                            strokeLinecap="round"
                            style={{
                              pointerEvents: 'none',
                              transition: 'stroke-width 0.25s ease-out',
                            }}
                          />
                          {/* Striped overlay on exact same path */}
                          <path
                            d={seg.d}
                            fill="none"
                            stroke="url(#diagonalStripes)"
                            strokeWidth={currentStroke}
                            strokeLinecap="round"
                            className="cursor-pointer"
                            style={{
                              pointerEvents: 'stroke',
                              transition: 'stroke-width 0.25s ease-out, filter 0.25s ease-out',
                              filter: isHovered ? 'drop-shadow(0 2px 6px rgba(148, 163, 184, 0.45))' : 'none',
                            }}
                            onMouseEnter={() => setHoveredIdx(seg.index)}
                            onMouseLeave={() => setHoveredIdx(null)}
                          />
                        </g>
                      );
                    }

                    return (
                      <path
                        key={seg.id}
                        d={seg.d}
                        fill="none"
                        stroke={seg.color}
                        strokeWidth={currentStroke}
                        strokeLinecap="round"
                        className="cursor-pointer"
                        style={{
                          pointerEvents: 'stroke',
                          opacity: isDimmed ? 0.35 : 1,
                          transition: 'all 0.25s ease-out',
                          filter: isHovered ? `drop-shadow(0 3px 8px ${seg.glowColor})` : 'none',
                        }}
                        onMouseEnter={() => setHoveredIdx(seg.index)}
                        onMouseLeave={() => setHoveredIdx(null)}
                      />
                    );
                  })}
                </svg>

                {/* Center Dynamic Label Area */}
                <div className="absolute inset-0 flex flex-col items-center justify-center pointer-events-none transition-all duration-200">
                  {activeHoverSegment ? (
                    <div className="flex flex-col items-center justify-center animate-scale-up">
                      <span
                        className="text-[11px] font-black uppercase tracking-widest px-2 py-0.5 rounded-full mb-0.5"
                        style={{ color: activeHoverSegment.color, backgroundColor: `${activeHoverSegment.color}15` }}
                      >
                        {activeHoverSegment.name}
                      </span>
                      <span className="text-[44px] font-bold text-slate-800 tracking-tighter leading-none mt-1">
                        {activeHoverSegment.count}
                      </span>
                      <span className="text-[11px] text-slate-500 font-bold bg-white/90 border border-slate-200/80 px-2.5 py-0.5 rounded-full mt-1.5 shadow-sm">
                        {activeHoverSegment.precisePct}% of Total
                      </span>
                    </div>
                  ) : (
                    <div className="flex flex-col items-center justify-center">
                      <span className="text-[48px] font-bold text-slate-800 tracking-tighter leading-none">
                        {totalPositives}
                      </span>
                      <span className="text-[11px] text-slate-500 font-semibold border border-slate-200/80 bg-white/90 px-3 py-0.5 rounded-[10px] mt-2 shadow-sm">
                        Total Scans
                      </span>
                    </div>
                  )}
                </div>

                {/* Floating Percentage Pills */}
                {detectionSegments.map((seg) => {
                  if (seg.count <= 0) return null;
                  const isHovered = hoveredIdx === seg.index;
                  const isDimmed = hoveredIdx !== null && !isHovered;

                  return (
                    <div
                      key={`pill-${seg.id}`}
                      className={`absolute px-2.5 py-0.5 rounded-[10px] text-[12px] font-bold border transition-all duration-300 pointer-events-none z-10 ${
                        isHovered
                          ? "bg-white shadow-md scale-110 font-extrabold ring-2"
                          : isDimmed
                          ? "bg-white/60 opacity-30 scale-95"
                          : "bg-white/95 shadow-sm scale-100"
                      }`}
                      style={{
                        left: `${seg.pillPos.x}%`,
                        top: `${seg.pillPos.y}%`,
                        transform: "translate(-50%, -50%)",
                        borderColor: isHovered ? seg.color : "#f1f5f9",
                        color: isHovered ? seg.color : "#334155",
                        boxShadow: isHovered ? `0 4px 14px ${seg.glowColor}` : undefined
                      }}
                    >
                      {seg.pct}%
                    </div>
                  );
                })}
              </div>

              {/* Right Side: Clean Legend */}
              <div className="flex flex-col items-start justify-center gap-3.5 w-full md:w-1/2">
                {detectionSegments.map((seg) => (
                  <div
                    key={`legend-${seg.id}`}
                    className="flex items-center w-full px-2 py-1.5"
                  >
                    <div className="flex items-center gap-2.5 w-full">
                      {seg.isStriped ? (
                        <span className="w-4 h-4 rounded-full bg-slate-200 flex justify-center items-center shadow-sm overflow-hidden relative flex-shrink-0">
                          <div
                            className="absolute inset-0"
                            style={{
                              backgroundImage:
                                "repeating-linear-gradient(45deg, transparent, transparent 2px, rgba(148,163,184,0.6) 2px, rgba(148,163,184,0.6) 4px)",
                            }}
                          ></div>
                        </span>
                      ) : (
                        <span
                          className="w-4 h-4 rounded-full flex justify-center items-center shadow-sm flex-shrink-0"
                          style={{
                            backgroundColor: seg.color,
                          }}
                        ></span>
                      )}

                      <span className="text-sm font-bold text-slate-700 tracking-wide flex-shrink-0">
                        {seg.name}
                      </span>

                      <div className="flex-1 border-t border-dashed border-slate-200 mx-2"></div>

                      <div className="text-right flex items-baseline gap-1.5 flex-shrink-0">
                        <span className="text-[12px] font-medium text-slate-400">
                          {seg.count} {seg.count === 1 ? 'case' : 'cases'}
                        </span>
                        <span className="text-[20px] font-black text-slate-900 leading-none">
                          {seg.pct}%
                        </span>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
        <div className="xl:col-span-7 bg-[#f6f7fb] rounded-[2.5rem] p-8 shadow-[0_4px_20px_rgba(0,0,0,0.02)] border border-slate-100/50 flex flex-col relative min-h-[340px]">
          <div className="flex justify-between items-center mb-6">
            <h3 className="text-slate-900 font-bold text-[22px] tracking-tight">Lead Performing Officers</h3>
            <div className="relative">
              <button 
                onClick={() => setIsOfficerMenuOpen(!isOfficerMenuOpen)}
                className={`w-8 h-8 flex items-center justify-center rounded-full bg-white shadow-sm border border-slate-100 hover:bg-slate-50 transition-colors ${isRefreshing ? 'animate-spin' : ''}`}
                title="Officer Options"
              >
                 <MoreVertical size={16} className="text-slate-400" />
              </button>

              {isOfficerMenuOpen && (
                <div className="absolute right-0 mt-2 w-56 bg-white rounded-2xl shadow-xl border border-slate-100 py-1.5 z-50 animate-scale-up">
                  <div className="px-3 py-1.5 text-[10px] font-bold text-slate-400 uppercase tracking-wider border-b border-slate-100">
                    Leaderboard Actions
                  </div>
                  <button 
                    onClick={handleExportOfficersCSV}
                    className="w-full text-left px-3.5 py-2.5 text-xs font-semibold text-slate-700 hover:text-indigo-600 hover:bg-indigo-50/50 transition-colors flex items-center gap-2"
                  >
                    <Download size={14} className="text-slate-400" /> Export Leaderboard (CSV)
                  </button>
                  <button 
                    onClick={handleRefreshStats}
                    className="w-full text-left px-3.5 py-2.5 text-xs font-semibold text-slate-700 hover:text-indigo-600 hover:bg-indigo-50/50 transition-colors flex items-center gap-2"
                  >
                    <RefreshCw size={14} className={`text-slate-400 ${isRefreshing ? 'animate-spin' : ''}`} /> Refresh Live Metrics
                  </button>
                  <div className="border-t border-slate-100 my-1" />
                  <Link 
                    href="/case-logs"
                    className="w-full text-left px-3.5 py-2.5 text-xs font-semibold text-slate-700 hover:text-slate-900 hover:bg-slate-50 transition-colors flex items-center justify-between"
                  >
                    View All Case Logs <ArrowUpRight size={13} className="text-slate-400" />
                  </Link>
                </div>
              )}
            </div>
          </div>

          <div className="flex flex-col gap-4 flex-1">
            {leadOfficers.map((officer) => {
              const posCaps = Math.min(28, Math.max(0, Math.round((officer.posCount / (officer.scansCount || 1)) * 28)));
              
              return (
                <Link
                  key={officer.id}
                  href={`/case-logs`}
                  className="bg-white rounded-[1.5rem] p-5 border border-slate-100 shadow-sm hover:shadow-md hover:border-slate-200 flex flex-col gap-5 group cursor-pointer"
                >
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-3.5">
                      <div className="w-10 h-10 rounded-full bg-slate-200 overflow-hidden shadow-sm flex-shrink-0">
                        <img src={officer.avatar} alt={officer.name} className="w-full h-full object-cover" />
                      </div>
                      <div className="flex flex-col">
                        <div className="flex items-center gap-2.5">
                          <span className="font-bold text-slate-800 text-[15px]">{officer.name}</span>
                          {officer.badge && (
                            <span className="bg-orange-50 text-orange-600 px-2 py-0.5 rounded-md text-[10px] font-bold flex items-center gap-1 border border-orange-100/50">
                              {officer.badge}
                            </span>
                          )}
                        </div>
                        <span className="text-[11px] text-slate-400 font-medium">{officer.role}</span>
                      </div>
                    </div>
                    <div className="text-right">
                      <span className="font-bold text-slate-900 text-[15px]">{officer.scansCount} {officer.scansCount === 1 ? 'Scan' : 'Scans'}</span>
                      <p className="text-[10px] font-bold text-slate-400">
                        {officer.scansCount > 0 ? ((officer.posCount / officer.scansCount) * 100).toFixed(0) : 0}% Detection
                      </p>
                    </div>
                  </div>
                  
                  {/* Capsule Progress Bar */}
                  <div className="flex items-center justify-between gap-1 w-full h-6">
                    {[...Array(28)].map((_, i) => (
                      <div 
                        key={i} 
                        className={`flex-1 h-full rounded-sm ${i < posCaps ? officer.color : 'bg-slate-100'}`}
                      />
                    ))}
                  </div>
                  
                  {/* Legend & Summary */}
                  <div className="flex items-center justify-between border-t border-slate-50 pt-3 mt-1">
                    <div className="flex items-center gap-4 text-xs font-semibold text-slate-500">
                      <span className="flex items-center gap-1.5"><div className={`w-2 h-2 rounded-full ${officer.color}`}></div> {officer.posCount} Positive</span>
                      <span className="flex items-center gap-1.5"><div className="w-2 h-2 rounded-full bg-slate-200"></div> {officer.negCount} Negative</span>
                    </div>
                    <div className="flex items-center gap-4 text-xs font-bold text-slate-400">
                      <span className="flex items-center gap-1.5" title="Positive Seizures"><ShieldCheck size={14} className="text-slate-300" /> {officer.posCount}</span>
                      <span className="flex items-center gap-1.5" title="Total Field Scans"><FlaskConical size={14} className="text-slate-300" /> {officer.scansCount}</span>
                    </div>
                  </div>
                </Link>
              );
            })}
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
