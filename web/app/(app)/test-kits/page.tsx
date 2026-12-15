"use client";

import React from "react";
import { Microscope, Activity, Cpu, FlaskConical, AlertTriangle, ChevronRight, Download } from "lucide-react";
import dynamic from "next/dynamic";

const PdfViewer = dynamic(() => import("@/components/PdfViewer"), { ssr: false });

export default function TestKitsPage() {

  return (
    <>
      <main className="flex-1 px-4 md:px-8 lg:px-12 flex flex-col gap-6 w-full max-w-[2200px] mx-auto relative pb-32">
        <div className="flex justify-between items-end mb-8 mt-4">
          <div>
            <h1 className="text-6xl font-black text-slate-900 tracking-tighter flex items-center gap-4 leading-none">
              NARK<sup className="-ml-2 text-2xl">®</sup> II <br/><span className="text-slate-400">System.</span>
            </h1>
            <p className="text-slate-500 font-medium mt-6 max-w-2xl text-lg">
              System Matrix & Table Methodology Context for the digital companion app integration.
            </p>
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          
          {/* Main Context Column */}
          <div className="lg:col-span-2 flex flex-col gap-6">
            
            <div className="bg-white rounded-[2.5rem] p-10 md:p-12 shadow-soft border-0">
              <div className="relative z-10">
                <h2 className="text-3xl font-black text-[#0f172a] mb-6 flex items-center gap-3 tracking-tight">
                  <Activity className="text-slate-400" size={28} />
                  Methodology Context
                </h2>
                <p className="text-slate-600 leading-relaxed text-base font-medium">
                  This system utilizes a staged battery test matrix. An initial screen using <strong>Test 01 (Marquis Reagent)</strong> produces a primary color change that directs the officer to specific secondary confirmation tests, such as moving to Tests 02, 10, or 11 for opiates.
                </p>
              </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div className="bg-white rounded-[2.5rem] p-10 md:p-12 shadow-soft border-0 hover:-translate-y-1 transition-transform">
                <h2 className="text-2xl font-black text-[#0f172a] tracking-tight mb-4 flex items-center gap-3">
                  <FlaskConical className="text-[#3b82f6]" size={24} />
                  Multi-Stage Protocol
                </h2>
                <p className="text-slate-600 leading-relaxed text-sm font-medium">
                  The matrix relies on a sequence of internal ampoule breakages. Clear squares on the reference chart denote that <strong>no color development</strong> is expected at that specific stage of the test.
                </p>
              </div>

              <div className="bg-white rounded-[2.5rem] p-10 md:p-12 shadow-soft border-0 hover:-translate-y-1 transition-transform">
                <h2 className="text-2xl font-black text-[#0f172a] tracking-tight mb-4 flex items-center gap-3">
                  <Cpu className="text-[#0ea5e9]" size={24} />
                  Algorithmic Hue Target
                </h2>
                <p className="text-slate-600 leading-relaxed text-sm font-medium">
                  For the digital companion, the optical reaction window is mapped to the specific reaction times and expected hues listed on the table. For example, the algorithm tracks the Marquis reagent transitioning from orange to purple to presumptively identify Heroin or Morphine.
                </p>
              </div>
            </div>
          </div>

          {/* Side Column */}
          <div className="flex flex-col gap-6">
            
            <div className="bg-white rounded-[2.5rem] p-10 md:p-12 shadow-soft border-0 h-full relative overflow-hidden">
              <h2 className="text-3xl font-black tracking-tight mb-8 flex items-center gap-3 relative z-10 text-[#0f172a]">
                <FlaskConical className="text-[#f43f5e]" size={28} />
                Classifications
              </h2>

              <ul className="space-y-4 relative z-10">
                <li className="bg-white rounded-[1.5rem] p-6 border border-slate-100 shadow-[0_2px_10px_rgba(0,0,0,0.02)]">
                  <div className="font-black text-[15px] mb-3 text-[#0f172a] flex justify-between items-center tracking-tight">
                    Marquis Reagent <span className="bg-slate-50 px-3 py-1 rounded-full text-[9px] text-slate-500 font-bold uppercase tracking-widest border border-slate-100">Test 01</span>
                  </div>
                  <p className="text-sm text-slate-500 font-medium leading-relaxed">
                    Changes from orange to brown within 12 seconds for Amphetamines/Methamphetamine, and orange to black for MDMA.
                  </p>
                </li>

                <li className="bg-white rounded-[1.5rem] p-6 border border-slate-100 shadow-[0_2px_10px_rgba(0,0,0,0.02)]">
                  <div className="font-black text-[15px] mb-3 text-[#0f172a] flex justify-between items-center tracking-tight">
                    Sodium Nitroprusside <span className="bg-slate-50 px-3 py-1 rounded-full text-[9px] text-slate-500 font-bold uppercase tracking-widest border border-slate-100">Test 15</span>
                  </div>
                  <p className="text-sm text-slate-500 font-medium leading-relaxed">
                    Indicates Methamphetamine or MDMA through Navy Blue development.
                  </p>
                </li>

                <li className="bg-white rounded-[1.5rem] p-6 border border-slate-100 shadow-[0_2px_10px_rgba(0,0,0,0.02)]">
                  <div className="font-black text-[15px] mb-3 text-[#0f172a] flex justify-between items-center tracking-tight">
                    Mecke's Modified <span className="bg-slate-50 px-3 py-1 rounded-full text-[9px] text-slate-500 font-bold uppercase tracking-widest border border-slate-100">Test 11</span>
                  </div>
                  <p className="text-sm text-slate-500 font-medium leading-relaxed">
                    Indicates Heroin upon generating a dark green color after breaking the right ampoule.
                  </p>
                </li>
              </ul>
            </div>

          </div>

        </div>
        {/* NARK II Chart PDF Display */}
        <div className="mt-6 bg-white/40 backdrop-blur-xl rounded-[2rem] p-6 shadow-[0_8px_30px_rgb(0,0,0,0.04)] border border-white/60">
          <div className="flex justify-between items-center mb-4 px-2">
            <h2 className="text-xl font-bold text-slate-800">
              NARK® II Color Identification Chart
            </h2>
            <a 
              href="/nark-chart.pdf" 
              download="NARK_II_Color_Identification_Chart.pdf"
              className="flex items-center gap-2 px-4 py-2 bg-indigo-50 hover:bg-indigo-100 text-indigo-600 rounded-full font-semibold text-sm transition-colors border border-indigo-200/50"
            >
              <Download size={16} />
              Download Chart
            </a>
          </div>
          <div className="rounded-2xl overflow-hidden border border-slate-200/50 shadow-inner w-full bg-white flex items-center justify-center p-4">
            <PdfViewer file="/nark-chart.pdf" />
          </div>
        </div>

        <div className="flex justify-between items-end mb-8 mt-16">
          <div>
            <h1 className="text-6xl font-black text-slate-900 tracking-tighter flex items-center gap-4 leading-none">
              NIK<sup className="-ml-2 text-2xl">®</sup> <br/><span className="text-slate-400">System.</span>
            </h1>
            <p className="text-slate-500 font-medium mt-6 max-w-2xl text-lg">
              Sequential Branching Decision Tree for digital companion app integration.
            </p>
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          
          {/* Main Context Column */}
          <div className="lg:col-span-2 flex flex-col gap-6">
            
            <div className="bg-white rounded-[2.5rem] p-10 md:p-12 shadow-soft border-0">
              <div className="relative z-10">
                <h2 className="text-3xl font-black text-[#0f172a] mb-6 flex items-center gap-3 tracking-tight">
                  <Activity className="text-slate-400" size={28} />
                  Methodology Context
                </h2>
                <p className="text-slate-600 leading-relaxed text-base font-medium">
                  This system operates as a sequential branching decision tree. Operators must start universally with <strong>Test A (Marquis Reagent)</strong> and follow arrows based on solid color development, color shifts, or no color development to subsequent lettered tests (e.g., Tests B, U, L, K, or G).
                </p>
              </div>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div className="bg-white rounded-[2.5rem] p-10 md:p-12 shadow-soft border-0 hover:-translate-y-1 transition-transform">
                <h2 className="text-2xl font-black text-[#0f172a] tracking-tight mb-4 flex items-center gap-3">
                  <FlaskConical className="text-[#10b981]" size={24} />
                  Multi-Stage Breakage & "NC" Protocol
                </h2>
                <p className="text-slate-600 leading-relaxed text-sm font-medium">
                  Operators crush ampoules in numbered sequence and note the resulting color layer or shifts. A result of <strong>"NC" (No Color)</strong> is a valid and critical branching point on the flowchart that directs the operator to a specific downstream test.
                </p>
              </div>

              <div className="bg-white rounded-[2.5rem] p-10 md:p-12 shadow-soft border-0 hover:-translate-y-1 transition-transform">
                <h2 className="text-2xl font-black text-[#0f172a] tracking-tight mb-4 flex items-center gap-3">
                  <Cpu className="text-[#3b82f6]" size={24} />
                  Step-by-Step Validation Guidance
                </h2>
                <p className="text-slate-600 leading-relaxed text-sm font-medium">
                  To enforce procedural validity, the digital app must prompt the officer through the exact sequence dictated by the decision tree. For example, if Test A turns orange, the flowchart specifically directs the sequence to either Test U or Test L.
                </p>
              </div>
            </div>
          </div>

          {/* Side Column */}
          <div className="flex flex-col gap-6">
            
            <div className="bg-white rounded-[2.5rem] p-10 md:p-12 shadow-soft border-0 h-full relative overflow-hidden">
              <h2 className="text-3xl font-black tracking-tight mb-8 flex items-center gap-3 relative z-10 text-[#0f172a]">
                <FlaskConical className="text-[#f43f5e]" size={28} />
                Routing Reagents
              </h2>

              <ul className="space-y-4 relative z-10">
                <li className="bg-white rounded-[1.5rem] p-6 border border-slate-100 shadow-[0_2px_10px_rgba(0,0,0,0.02)]">
                  <div className="font-black text-[15px] mb-3 text-[#0f172a] flex justify-between items-center tracking-tight">
                    Duquenois-Levine <span className="bg-slate-50 px-3 py-1 rounded-full text-[9px] text-slate-500 font-bold uppercase tracking-widest border border-slate-100">Test E</span>
                  </div>
                  <p className="text-sm text-slate-500 font-medium leading-relaxed">
                    Targets Marijuana and THC. Warning: over-saturation of plant material can cause false readings; sample reduction is required.
                  </p>
                </li>

                <li className="bg-white rounded-[1.5rem] p-6 border border-slate-100 shadow-[0_2px_10px_rgba(0,0,0,0.02)]">
                  <div className="font-black text-[15px] mb-3 text-[#0f172a] flex justify-between items-center tracking-tight">
                    Scott Reagent (mod) <span className="bg-slate-50 px-3 py-1 rounded-full text-[9px] text-slate-500 font-bold uppercase tracking-widest border border-slate-100">Test G</span>
                  </div>
                  <p className="text-sm text-slate-500 font-medium leading-relaxed">
                    Targets Cocaine HCl and Cocaine Base, resulting in a blue precipitate or blue specks in a pink layer.
                  </p>
                </li>
                
                <li className="bg-white rounded-[1.5rem] p-6 border border-slate-100 shadow-[0_2px_10px_rgba(0,0,0,0.02)]">
                  <div className="font-black text-[15px] mb-3 text-[#0f172a] flex justify-between items-center tracking-tight">
                    Ehrlich's <span className="bg-slate-50 px-3 py-1 rounded-full text-[9px] text-slate-500 font-bold uppercase tracking-widest border border-slate-100">Test D</span>
                  </div>
                  <p className="text-sm text-slate-500 font-medium leading-relaxed">
                    Targets LSD.
                  </p>
                </li>
              </ul>
            </div>

          </div>

        </div>


        {/* NIK Chart Image Display */}
        <div className="mt-6 bg-white rounded-[2.5rem] p-8 md:p-12 shadow-soft border-0">
          <div className="flex justify-between items-center mb-6 px-2">
            <h2 className="text-2xl font-black text-[#0f172a] tracking-tight">
              NIK® Polytesting System Chart
            </h2>
            <a 
              href="/nik-chart.png" 
              download="NIK_Polytesting_System_Chart.png"
              className="flex items-center gap-2 px-6 py-3 bg-slate-50 hover:bg-slate-100 text-[#0f172a] rounded-full font-bold text-sm transition-colors border border-slate-100 shadow-sm"
            >
              <Download size={18} />
              Download Chart
            </a>
          </div>
          <div className="rounded-[1.5rem] overflow-hidden border border-slate-100 shadow-inner w-full bg-slate-50 flex items-center justify-center p-4">
            <img src="/nik-chart.png" alt="NIK Polytesting System Chart" className="w-full h-auto rounded-lg" />
          </div>
        </div>


        {/* Disclaimer Area */}
        <div className="mt-6 bg-amber-50/80 backdrop-blur-md rounded-2xl p-6 border border-amber-200/50 flex gap-4 items-start shadow-sm">
          <div className="w-10 h-10 rounded-full bg-amber-100 flex items-center justify-center text-amber-600 flex-shrink-0">
            <AlertTriangle size={20} />
          </div>
          <div className="flex flex-col gap-2">
            <h3 className="text-sm font-bold text-amber-900">Evidentiary Disclaimers</h3>
            <p className="text-sm text-amber-700/90 leading-relaxed">
              <strong>NARK II:</strong> The table explicitly notes that these colorimetric field reactions provide presumptive identification only. They do not act as a substitute for confirmatory laboratory analysis.
            </p>
            <p className="text-sm text-amber-700/90 leading-relaxed">
              <strong>NIK Polytesting:</strong> The flowchart mandates that operators must follow the arrows from one test to another and explicitly warns against jumping from sequence to sequence, establishing a strict chain-of-custody requirement for the testing procedure.
            </p>
          </div>
        </div>

      </main>
    </>
  );
}
