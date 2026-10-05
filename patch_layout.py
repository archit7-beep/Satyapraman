import re
import sys

with open('satyapraman-web/components/ScansDashboard.tsx', 'r', encoding='utf-8') as f:
    content = f.read()

# We know the return block starts at `  return (` followed by `<div className="bg-[#eaeff5] text-slate-900 font-sans min-h-screen`
start_idx = content.find('  return (\n    <div className="bg-[#eaeff5]')
if start_idx == -1:
    print("Could not find start index")
    sys.exit(1)

new_return_block = """  return (
    <div className="bg-[#eaeff5] text-slate-900 font-sans h-screen flex overflow-hidden text-sm md:text-base">
      <style dangerouslySetInnerHTML={{__html: `
        .shadow-soft { box-shadow: 0 12px 40px -10px rgba(0, 0, 0, 0.06), 0 0 15px rgba(0,0,0,0.02); }
        .shadow-sidebar { box-shadow: 5px 0 30px -10px rgba(0,0,0,0.05); }
        .heatmap-cell { width: 28px; height: 18px; border-radius: 4px; transition: transform 0.15s ease; cursor: pointer; }
        .heatmap-cell:hover { transform: scale(1.15); box-shadow: 0 2px 8px rgba(0,0,0,0.1); }
      `}} />

      {/* LEFT SIDEBAR */}
      <aside className="w-20 bg-white/60 backdrop-blur-md flex flex-col items-center py-6 shadow-sidebar z-20 h-full border-r border-white/40">
        <div className="mb-10 text-indigo-600">
          <Microscope size={28} className="drop-shadow-md" />
        </div>
        
        <div className="flex flex-col gap-6 flex-grow text-slate-400">
          <button className="hover:text-black transition-colors"><Search size={22} /></button>
          <button className="hover:text-black transition-colors"><ClipboardList size={22} /></button>
          <button className="hover:text-black transition-colors"><ShieldCheck size={22} /></button>
          <button className="hover:text-black transition-colors"><Timer size={22} /></button>
          <div className="w-10 h-px bg-slate-200 my-2"></div>
          <button className="hover:text-black transition-colors"><FileSignature size={22} /></button>
          <button className="hover:text-black transition-colors"><AlertCircle size={22} /></button>
        </div>

        <div className="mt-auto flex flex-col gap-6 text-slate-400">
          <button className="hover:text-black transition-colors"><TrendingUp size={22} /></button>
          <button className="w-10 h-10 bg-black text-white rounded-full flex items-center justify-center shadow-md">
            <Lock size={18} />
          </button>
        </div>
      </aside>

      {/* MAIN CONTENT AREA */}
      <div className="flex-1 flex flex-col h-full overflow-y-auto relative">
        
        {/* Top Navigation */}
        <nav className="flex justify-between items-center px-8 py-6 sticky top-0 z-10 backdrop-blur-sm bg-[#eaeff5]/80">
          <div className="flex items-center gap-2">
            <span className="text-2xl font-black tracking-tight text-slate-900">Satyapraman</span>
          </div>

          {/* Nav Links */}
          <div className="hidden lg:flex items-center gap-1">
            <a href="#" className="px-5 py-2.5 text-sm font-medium text-slate-600 hover:text-black hover:bg-black/5 rounded-full transition-colors">Test Kits</a>
            <a href="#" className="px-5 py-2.5 text-sm font-medium text-slate-600 hover:text-black hover:bg-black/5 rounded-full transition-colors">Field Logs</a>
            <a href="/case-logs" className="px-5 py-2.5 text-sm font-medium text-slate-600 hover:text-black hover:bg-black/5 rounded-full transition-colors">Forensics</a>
            <a href="/dashboard" className="px-6 py-2.5 text-sm font-medium bg-black text-white rounded-full shadow-md">Cases</a>
            <a href="#" className="px-5 py-2.5 text-sm font-medium text-slate-600 hover:text-black hover:bg-black/5 rounded-full transition-colors">Reports</a>
          </div>

          {/* Profile & Actions */}
          <div className="flex items-center gap-3">
            <button className="w-10 h-10 rounded-full bg-white shadow-soft flex items-center justify-center text-slate-500 hover:text-black transition">
              <Search size={18} />
            </button>
            <button className="w-10 h-10 rounded-full bg-white shadow-soft flex items-center justify-center text-slate-500 hover:text-black transition relative">
              <Bell size={18} />
              <span className="absolute top-2.5 right-2.5 w-2 h-2 bg-red-500 rounded-full border border-white"></span>
            </button>
            <img src="https://ui-avatars.com/api/?name=Officer+A&background=f3e8ff&color=6366f1&bold=true" alt="User" className="w-10 h-10 rounded-full shadow-soft ml-2" />
          </div>
        </nav>

        {/* Dashboard Content Grid */}
        <main className="flex-1 px-8 pb-8 flex flex-col gap-6 max-w-[1600px] w-full mx-auto">
          
          <div className="flex justify-between items-end mb-2">
            <h1 className="text-3xl font-bold text-slate-900 tracking-tight">Test Case Journeys</h1>
          </div>

          {/* LARGE TOP CARD (Flowchart/Trend Section) */}
          <div className="bg-white/80 backdrop-blur-md rounded-[2.5rem] p-8 shadow-soft border-none flex flex-col xl:flex-row gap-8 min-h-[400px]">
            {/* KPI Column */}
            <div className="w-full xl:w-64 flex flex-col gap-4 justify-between border-b xl:border-b-0 xl:border-r border-slate-200/60 pb-6 xl:pb-0 xl:pr-8">
              <div>
                <p className="text-sm font-medium text-slate-500 mb-1">Total Tests</p>
                <h3 className="text-4xl font-bold text-slate-900">{totalTests}</h3>
                <p className="text-xs font-semibold text-emerald-500 mt-1 flex items-center gap-1"><TrendingUp size={14}/> +3.2% active</p>
              </div>
              <div>
                <p className="text-sm font-medium text-slate-500 mb-1">Presumptive Positives</p>
                <h3 className="text-3xl font-bold text-slate-900">{positiveRate}%</h3>
                <p className="text-xs font-semibold text-emerald-500 mt-1 flex items-center gap-1"><TrendingUp size={14}/> +1.8% spike</p>
              </div>
              <div className="pt-4 border-t border-slate-200/60">
                <button className="w-full bg-slate-100 hover:bg-slate-200 text-slate-700 font-medium py-3 rounded-2xl flex items-center justify-center gap-2 transition-colors">
                  <span className="text-sm">Download Report</span>
                </button>
              </div>
            </div>

            {/* Line Chart Area */}
            <div className="flex-1 flex flex-col min-h-[300px]">
              <div className="flex justify-between items-center mb-6">
                <h3 className="text-lg font-semibold text-slate-900">National Testing Volume</h3>
                <div className="flex items-center gap-4 bg-white/50 px-4 py-2 rounded-full">
                  <div className="flex items-center gap-1.5 text-xs font-medium text-slate-600"><span className="w-2.5 h-2.5 rounded-full bg-indigo-500"></span> Total</div>
                  <div className="flex items-center gap-1.5 text-xs font-medium text-slate-600"><span className="w-2.5 h-2.5 rounded-full bg-orange-500"></span> Positive</div>
                </div>
              </div>
              <div className="relative flex-grow w-full h-full">
                <canvas ref={trendChartRef}></canvas>
              </div>
            </div>
          </div>

          {/* BOTTOM SPLIT GRID */}
          <div className="grid grid-cols-1 xl:grid-cols-2 gap-6 flex-1 min-h-[350px]">
            
            {/* Bottom Left: Suggested Knowledge / Pending Cases */}
            <div className="bg-white/80 backdrop-blur-md rounded-[2.5rem] p-8 shadow-soft border-none flex flex-col">
              <div className="flex justify-between items-center mb-6">
                <h3 className="text-lg font-semibold text-slate-900">Suggested Knowledge</h3>
                <div className="flex gap-2">
                  <button className="w-8 h-8 rounded-full bg-white shadow-sm flex items-center justify-center text-slate-500">+</button>
                  <button className="w-8 h-8 rounded-full bg-white shadow-sm flex items-center justify-center text-slate-500"><Search size={14}/></button>
                </div>
              </div>
              
              <div className="flex-1 flex flex-col gap-4 justify-center">
                <div className="flex items-center gap-4 group bg-white/50 p-4 rounded-2xl border border-white">
                  <div className="w-12 h-12 rounded-2xl bg-indigo-100 text-indigo-700 flex flex-col items-center justify-center flex-shrink-0 shadow-sm">
                    <span className="text-[10px] uppercase font-bold tracking-wider">Sep</span>
                    <span className="text-base font-bold leading-none">12</span>
                  </div>
                  <div className="flex-grow">
                    <p className="text-sm font-bold text-slate-900">Sign Cryptographic Hashes</p>
                    <p className="text-xs text-slate-500 mt-1 font-medium">12 records awaiting judicial signature</p>
                  </div>
                  <button className="px-4 py-2 rounded-full bg-indigo-600 text-white text-xs font-bold shadow-md hover:bg-indigo-500">Review</button>
                </div>

                <div className="flex items-center gap-4 group bg-white/50 p-4 rounded-2xl border border-white">
                  <div className="w-12 h-12 rounded-2xl bg-pink-100 text-pink-700 flex flex-col items-center justify-center flex-shrink-0 shadow-sm">
                    <span className="text-[10px] uppercase font-bold tracking-wider">Aug</span>
                    <span className="text-base font-bold leading-none">18</span>
                  </div>
                  <div className="flex-grow">
                    <p className="text-sm font-bold text-slate-900">Missing GPS Coordinates</p>
                    <p className="text-xs text-slate-500 mt-1 font-medium">18 Case Logs require manual location override</p>
                  </div>
                  <button className="px-4 py-2 rounded-full bg-pink-500 text-white text-xs font-bold shadow-md hover:bg-pink-400">Resolve</button>
                </div>
              </div>
            </div>

            {/* Bottom Right: Support Ticket Journey / Substance Types */}
            <div className="bg-white/80 backdrop-blur-md rounded-[2.5rem] p-8 shadow-soft border-none flex flex-col">
              <div className="flex justify-between items-center mb-6">
                <h3 className="text-lg font-semibold text-slate-900">Support Ticket Journey</h3>
                <div className="flex gap-2">
                  <button className="w-8 h-8 rounded-full bg-white shadow-sm flex items-center justify-center text-slate-500">+</button>
                  <button className="w-8 h-8 rounded-full bg-white shadow-sm flex items-center justify-center text-slate-500"><TrendingUp size={14}/></button>
                </div>
              </div>

              <div className="flex flex-col sm:flex-row items-center justify-center flex-grow gap-8 mt-4">
                <div className="relative w-56 h-56 flex-shrink-0">
                  <canvas ref={substanceChartRef}></canvas>
                </div>
                <div className="flex flex-col gap-4">
                  <div className="flex items-center justify-between gap-6">
                    <div className="flex items-center gap-2"><span className="w-3 h-3 rounded-full bg-indigo-500"></span><span className="text-sm font-bold">Meth</span></div>
                    <span className="text-sm text-slate-500 font-medium">21.8%</span>
                  </div>
                  <div className="flex items-center justify-between gap-6">
                    <div className="flex items-center gap-2"><span className="w-3 h-3 rounded-full bg-orange-500"></span><span className="text-sm font-bold">Cocaine</span></div>
                    <span className="text-sm text-slate-500 font-medium">22.8%</span>
                  </div>
                  <div className="flex items-center justify-between gap-6">
                    <div className="flex items-center gap-2"><span className="w-3 h-3 rounded-full bg-emerald-500"></span><span className="text-sm font-bold">Opioids</span></div>
                    <span className="text-sm text-slate-500 font-medium">18.8%</span>
                  </div>
                  <div className="flex items-center justify-between gap-6">
                    <div className="flex items-center gap-2"><span className="w-3 h-3 rounded-full bg-pink-400"></span><span className="text-sm font-bold">Cathinones</span></div>
                    <span className="text-sm text-slate-500 font-medium">10.3%</span>
                  </div>
                </div>
              </div>
            </div>

          </div>
        </main>
      </div>
    </div>
  );
}
"""

new_content = content[:start_idx] + new_return_block

with open('satyapraman-web/components/ScansDashboard.tsx', 'w', encoding='utf-8') as f:
    f.write(new_content)
    print("Dashboard layout replaced successfully.")
