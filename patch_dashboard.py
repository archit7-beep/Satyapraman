import re
import sys

with open('satyapraman-web/components/ScansDashboard.tsx', 'r', encoding='utf-8') as f:
    content = f.read()

# Add import for AppLayout
if 'import AppLayout' not in content:
    content = content.replace('import { supabase } from "@/lib/supabase";', 'import { supabase } from "@/lib/supabase";\nimport AppLayout from "@/components/AppLayout";')

# We need to replace the entire return block.
start_idx = content.find('  return (\n    <div className="bg-[#eaeff5]')
if start_idx == -1:
    print("Could not find start index")
    sys.exit(1)

new_return_block = """  return (
    <AppLayout activeTab="Dashboard">
        {/* Dashboard Content Grid */}
        <main className="flex-1 px-10 pb-10 flex flex-col gap-6 w-full max-w-[1600px] mx-auto">
          
          <div className="flex justify-between items-end mb-2">
            <h1 className="text-3xl font-extrabold text-slate-900 tracking-tight">Test Case Journeys</h1>
          </div>

          {/* LARGE TOP CARD (Flowchart / Trend Section) */}
          <div className="bg-white/80 backdrop-blur-xl rounded-[2.5rem] p-8 shadow-soft border border-white/50 flex flex-col xl:flex-row gap-8 min-h-[420px]">
            {/* KPI Column */}
            <div className="w-full xl:w-72 flex flex-col gap-6 justify-between border-b xl:border-b-0 xl:border-r border-slate-200/60 pb-6 xl:pb-0 xl:pr-8">
              <div>
                <div className="flex items-center justify-between mb-2">
                  <p className="text-sm font-bold text-slate-500 uppercase tracking-wider">Total Volume</p>
                  <div className="w-8 h-8 rounded-full bg-indigo-50 flex items-center justify-center text-indigo-600"><ClipboardList size={14}/></div>
                </div>
                <h3 className="text-5xl font-black text-slate-900">{totalTests}</h3>
                <p className="text-xs font-bold text-emerald-500 mt-2 flex items-center gap-1"><TrendingUp size={14}/> +3.2% vs last month</p>
              </div>
              
              <div>
                <div className="flex items-center justify-between mb-2">
                  <p className="text-sm font-bold text-slate-500 uppercase tracking-wider">Positive Rate</p>
                  <div className="w-8 h-8 rounded-full bg-orange-50 flex items-center justify-center text-orange-600"><FlaskConical size={14}/></div>
                </div>
                <h3 className="text-4xl font-black text-slate-900">{positiveRate}%</h3>
                <p className="text-xs font-bold text-emerald-500 mt-2 flex items-center gap-1"><TrendingUp size={14}/> +1.8% vs last month</p>
              </div>

              <div className="pt-6 border-t border-slate-200/60">
                <button className="w-full bg-slate-100 hover:bg-slate-200 text-slate-700 font-bold py-3.5 rounded-2xl flex items-center justify-center gap-2 transition-colors">
                  <span>Export Report</span>
                </button>
              </div>
            </div>

            {/* Line Chart Area */}
            <div className="flex-1 flex flex-col min-h-[300px]">
              <div className="flex justify-between items-center mb-6">
                <h3 className="text-lg font-bold text-slate-900">National Case Identification Pipeline</h3>
                <div className="flex items-center gap-4 bg-white px-4 py-2 rounded-full shadow-sm">
                  <div className="flex items-center gap-1.5 text-xs font-bold text-slate-600"><span className="w-3 h-3 rounded-full bg-indigo-500"></span> Executed</div>
                  <div className="flex items-center gap-1.5 text-xs font-bold text-slate-600"><span className="w-3 h-3 rounded-full bg-orange-500"></span> Positive</div>
                </div>
              </div>
              <div className="relative flex-grow w-full h-full">
                <canvas ref={trendChartRef}></canvas>
              </div>
            </div>
          </div>

          {/* BOTTOM SPLIT GRID */}
          <div className="grid grid-cols-1 xl:grid-cols-2 gap-6 flex-1 min-h-[380px]">
            
            {/* Bottom Left: Suggested Knowledge / Pending Cases */}
            <div className="bg-white/80 backdrop-blur-xl rounded-[2.5rem] p-8 shadow-soft border border-white/50 flex flex-col">
              <div className="flex justify-between items-center mb-6">
                <h3 className="text-lg font-bold text-slate-900">Suggested Action Items</h3>
                <div className="flex gap-2">
                  <button className="w-8 h-8 rounded-full bg-white shadow-sm flex items-center justify-center text-slate-500 hover:text-black font-medium transition">+</button>
                  <button className="w-8 h-8 rounded-full bg-white shadow-sm flex items-center justify-center text-slate-500 hover:text-black transition"><Search size={14}/></button>
                </div>
              </div>
              
              <div className="flex-1 flex flex-col gap-4">
                {/* Table Header */}
                <div className="grid grid-cols-12 gap-4 text-xs font-bold text-slate-400 uppercase tracking-wider px-4 mb-2">
                  <div className="col-span-5">Subject</div>
                  <div className="col-span-3">Status</div>
                  <div className="col-span-4 text-right">Assigned To</div>
                </div>

                {/* Row 1 */}
                <div className="grid grid-cols-12 gap-4 items-center bg-white/50 p-4 rounded-2xl hover:bg-white transition-colors cursor-pointer border border-white">
                  <div className="col-span-5 flex flex-col">
                    <span className="text-sm font-bold text-slate-900">Sign Hashes</span>
                    <span className="text-xs text-slate-500 font-medium">12 records waiting</span>
                  </div>
                  <div className="col-span-3">
                    <span className="bg-blue-100 text-blue-700 text-xs font-bold px-3 py-1.5 rounded-md">Executed</span>
                  </div>
                  <div className="col-span-4 text-right">
                    <span className="text-sm font-semibold text-slate-600">Sam Frank</span>
                  </div>
                </div>

                {/* Row 2 */}
                <div className="grid grid-cols-12 gap-4 items-center bg-white/50 p-4 rounded-2xl hover:bg-white transition-colors cursor-pointer border border-white">
                  <div className="col-span-5 flex flex-col">
                    <span className="text-sm font-bold text-slate-900">Missing GPS</span>
                    <span className="text-xs text-slate-500 font-medium">18 cases</span>
                  </div>
                  <div className="col-span-3">
                    <span className="bg-red-100 text-red-700 text-xs font-bold px-3 py-1.5 rounded-md">Scheduled</span>
                  </div>
                  <div className="col-span-4 text-right">
                    <span className="text-sm font-semibold text-slate-600">Nikki Olay</span>
                  </div>
                </div>
              </div>
            </div>

            {/* Bottom Right: Support Ticket Journey / Substance Types */}
            <div className="bg-white/80 backdrop-blur-xl rounded-[2.5rem] p-8 shadow-soft border border-white/50 flex flex-col">
              <div className="flex justify-between items-center mb-6">
                <h3 className="text-lg font-bold text-slate-900">Support Ticket Journey</h3>
                <div className="flex gap-2">
                  <button className="w-8 h-8 rounded-full bg-white shadow-sm flex items-center justify-center text-slate-500 hover:text-black font-medium transition">+</button>
                  <button className="w-8 h-8 rounded-full bg-white shadow-sm flex items-center justify-center text-slate-500 hover:text-black transition"><TrendingUp size={14}/></button>
                </div>
              </div>

              <div className="flex flex-col sm:flex-row items-center justify-center flex-grow gap-12 mt-4 relative">
                <div className="relative w-64 h-64 flex-shrink-0">
                  <canvas ref={substanceChartRef}></canvas>
                </div>
                <div className="flex flex-col gap-5">
                  <div className="flex items-center justify-between gap-8">
                    <div className="flex items-center gap-3"><span className="w-4 h-4 rounded-full bg-indigo-500 shadow-sm"></span><span className="text-sm font-bold text-slate-700">Meth</span></div>
                    <span className="text-sm text-slate-400 font-bold">21.8%</span>
                  </div>
                  <div className="flex items-center justify-between gap-8">
                    <div className="flex items-center gap-3"><span className="w-4 h-4 rounded-full bg-orange-500 shadow-sm"></span><span className="text-sm font-bold text-slate-700">Cocaine</span></div>
                    <span className="text-sm text-slate-400 font-bold">22.8%</span>
                  </div>
                  <div className="flex items-center justify-between gap-8">
                    <div className="flex items-center gap-3"><span className="w-4 h-4 rounded-full bg-emerald-500 shadow-sm"></span><span className="text-sm font-bold text-slate-700">Opioids</span></div>
                    <span className="text-sm text-slate-400 font-bold">18.8%</span>
                  </div>
                  <div className="flex items-center justify-between gap-8">
                    <div className="flex items-center gap-3"><span className="w-4 h-4 rounded-full bg-pink-400 shadow-sm"></span><span className="text-sm font-bold text-slate-700">Cathinones</span></div>
                    <span className="text-sm text-slate-400 font-bold">10.3%</span>
                  </div>
                </div>
              </div>
            </div>

          </div>
        </main>
    </AppLayout>
  );
}
"""

new_content = content[:start_idx] + new_return_block

with open('satyapraman-web/components/ScansDashboard.tsx', 'w', encoding='utf-8') as f:
    f.write(new_content)
    print("ScansDashboard patched with AppLayout successfully.")
