import re
import sys

file_path = 'satyapraman-web/components/CaseLogs.tsx'

with open(file_path, 'r', encoding='utf-8') as f:
    content = f.read()

start_idx = content.find('  return (\n    <AppLayout')
if start_idx == -1:
    print("Could not find start index")
    sys.exit(1)

new_return_block = """  return (
    <AppLayout activeTab="Case Logs">
        <style dangerouslySetInnerHTML={{__html: `
          .crextio-bg { background: linear-gradient(135deg, rgba(255,255,255,0.7) 0%, rgba(255,245,215,0.6) 100%); }
          .crextio-row:hover { background-color: #ffd966; border-radius: 9999px; transform: scale(1.01); transition: all 0.2s ease; box-shadow: 0 4px 15px rgba(255,217,102,0.4); }
          .crextio-selected { background-color: #ffd966 !important; border-radius: 9999px; }
        `}} />
        <main className="flex-1 px-10 pb-10 flex flex-col gap-6 w-full max-w-[1600px] mx-auto relative">
          
          <div className="flex justify-between items-end mb-2">
            <div>
              <h1 className="text-4xl font-light text-slate-800 tracking-tight">Case Logs</h1>
            </div>
          </div>

          {/* Crextio Stats Summary Area (Optional representation) */}
          <div className="flex justify-between items-center w-full max-w-4xl mb-2">
             <div className="flex items-center gap-4">
                <div className="flex flex-col">
                   <span className="text-xs text-slate-500 font-medium mb-1">Total Logs</span>
                   <div className="bg-slate-800 text-white px-4 py-1.5 rounded-full text-sm font-medium">100%</div>
                </div>
                <div className="flex flex-col flex-grow">
                   <span className="text-xs text-slate-500 font-medium mb-1">Positive</span>
                   <div className="bg-[#ffd966] text-slate-800 px-6 py-1.5 rounded-full text-sm font-medium w-64">14%</div>
                </div>
             </div>
             <div className="flex items-center gap-3">
               <button className="bg-white/80 border border-white shadow-sm px-4 py-2 rounded-full text-sm text-slate-600 font-medium flex items-center gap-2">Filters <ChevronDown size={14}/></button>
               <button className="bg-white/80 border border-white shadow-sm px-4 py-2 rounded-full text-sm text-slate-600 font-medium flex items-center gap-2">Sort <ChevronDown size={14}/></button>
             </div>
          </div>

          {/* Main Crextio Table Container */}
          <div className="crextio-bg backdrop-blur-xl rounded-[2.5rem] shadow-sm border border-white/60 flex flex-col overflow-hidden p-6 relative">
            
            {/* Control Bar (Crextio Style Pills) */}
            <div className="flex flex-wrap lg:flex-nowrap justify-between items-center gap-4 mb-6">
              
              <div className="flex flex-wrap items-center gap-2">
                <button className="bg-white px-4 py-2.5 rounded-full text-xs font-medium text-slate-600 shadow-sm flex items-center gap-1 hover:bg-slate-50">
                  Columns <ChevronDown size={14} className="text-slate-400" />
                </button>
                <button className="bg-white px-4 py-2.5 rounded-full text-xs font-medium text-slate-600 shadow-sm flex items-center gap-1 hover:bg-slate-50">
                  Operator <ChevronDown size={14} className="text-slate-400" />
                </button>
                <button className="bg-white px-4 py-2.5 rounded-full text-xs font-medium text-slate-600 shadow-sm flex items-center gap-1 hover:bg-slate-50">
                  Location <ChevronDown size={14} className="text-slate-400" />
                </button>
                <button className="bg-white px-4 py-2.5 rounded-full text-xs font-medium text-slate-600 shadow-sm flex items-center gap-1 hover:bg-slate-50">
                  Status <ChevronDown size={14} className="text-slate-400" />
                </button>
                
                <div className="relative ml-2">
                  <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={14} />
                  <input 
                    type="text" 
                    placeholder="Search" 
                    className="w-64 pl-10 pr-4 py-2.5 bg-white rounded-full text-xs font-medium focus:ring-2 focus:ring-[#ffd966] outline-none shadow-sm text-slate-700 placeholder:text-slate-400"
                  />
                </div>
              </div>

              <div className="flex items-center gap-2">
                <button className="w-10 h-10 bg-white rounded-full flex items-center justify-center text-slate-600 shadow-sm hover:bg-slate-50"><span className="text-lg">+</span></button>
                <button className="w-10 h-10 bg-white rounded-full flex items-center justify-center text-slate-600 shadow-sm hover:bg-slate-50"><span className="text-lg">=</span></button>
                <button className="bg-white px-5 py-2.5 rounded-full text-xs font-medium text-slate-600 shadow-sm flex items-center gap-2 hover:bg-slate-50">
                  <Download size={14} /> Export
                </button>
              </div>

            </div>

            {/* Table */}
            <div className="overflow-x-auto bg-white/40 rounded-[2rem] p-4 border border-white">
              <table className="w-full text-left border-collapse border-spacing-0">
                <thead>
                  <tr className="text-xs font-medium text-slate-500">
                    <th className="py-4 px-4 w-12 flex justify-center"><input type="checkbox" className="rounded border-gray-300 w-4 h-4" /></th>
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
                      <td colSpan={7} className="py-12 text-center text-slate-500 font-bold">
                        Loading secure evidentiary logs...
                      </td>
                    </tr>
                  ) : logs.length === 0 ? (
                    <tr>
                      <td colSpan={7} className="py-12 text-center text-slate-500 font-bold">
                        No records found in database.
                      </td>
                    </tr>
                  ) : (
                    logs.map((log, idx) => (
                      <React.Fragment key={log.id}>
                        <tr className={`crextio-row cursor-pointer transition-all ${idx === 1 ? 'crextio-selected' : ''}`} onClick={() => window.location.href = `/case-logs/${log.id}`}>
                          <td className="py-4 px-4 flex justify-center mt-1"><input type="checkbox" className="rounded border-gray-300 w-4 h-4 cursor-pointer" defaultChecked={idx === 1} onClick={(e) => e.stopPropagation()} /></td>
                          <td className="py-4 px-6 text-slate-800 whitespace-nowrap group-hover:text-black">
                            {new Date(log.created_at).toLocaleDateString('en-US', {month: 'short', day: 'numeric', year: 'numeric'})}
                          </td>
                          <td className="py-4 px-6 text-slate-600 whitespace-nowrap flex items-center gap-3">
                            <div className="w-8 h-8 rounded-full bg-slate-200 overflow-hidden flex items-center justify-center border border-white">
                              <img src={`https://ui-avatars.com/api/?name=${log.operator_id}&background=random&color=fff&bold=true`} alt="Op" />
                            </div>
                            {log.operator_id}
                          </td>
                          <td className="py-4 px-6 text-slate-600 whitespace-nowrap flex items-center gap-2">
                            <span className="text-base">📍</span> {log.latitude ? 'Verified GPS' : 'Offline'}
                          </td>
                          <td className="py-4 px-6 text-slate-600 font-mono text-xs whitespace-nowrap">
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
                                <button onClick={(e) => { e.stopPropagation(); window.open(log.pdf_url, '_blank'); }} className="text-slate-400 hover:text-slate-900 transition-colors">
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
        </main>
    </AppLayout>
  );
}
"""

new_content = content[:start_idx] + new_return_block

with open(file_path, 'w', encoding='utf-8') as f:
    f.write(new_content)
    print("CaseLogs heavily rewritten for Crextio UI.")
