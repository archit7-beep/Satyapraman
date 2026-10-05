import re
import sys

with open('satyapraman-web/components/CaseLogs.tsx', 'r', encoding='utf-8') as f:
    content = f.read()

if 'import AppLayout' not in content:
    content = content.replace('import { supabase } from "@/lib/supabase";', 'import { supabase } from "@/lib/supabase";\nimport AppLayout from "@/components/AppLayout";')

start_idx = content.find('  return (\n    <div className="bg-[#f6f5f3]')
if start_idx == -1:
    print("Could not find start index")
    sys.exit(1)

new_return_block = """  return (
    <AppLayout activeTab="Case Logs">
        <main className="flex-1 px-10 pb-10 flex flex-col gap-6 w-full max-w-[1600px] mx-auto">
          
          <div className="flex justify-between items-end mb-2">
            <div>
              <h1 className="text-3xl font-extrabold text-slate-900 tracking-tight">Centralized Searchable Log</h1>
              <p className="text-slate-500 mt-1 font-medium">Track field drug-testing records securely for NDPS and BSA compliance.</p>
            </div>
            <button className="bg-black text-white px-6 py-2.5 rounded-full font-bold shadow-md hover:scale-105 transition-transform flex items-center gap-2">
              <Download size={16}/> Export Logs
            </button>
          </div>

          {/* Data Table Section */}
          <div className="bg-white/80 backdrop-blur-xl rounded-[2.5rem] shadow-soft border border-white/50 flex flex-col overflow-hidden">
            
            {/* Control Bar */}
            <div className="p-6 xl:p-8 border-b border-gray-100 flex flex-col lg:flex-row justify-between items-center gap-6">
              <div className="relative w-full lg:w-[400px]">
                <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
                <input 
                  type="text" 
                  placeholder="Search by Hash or Operator ID..." 
                  className="w-full pl-12 pr-4 py-3 bg-white border border-gray-200 rounded-full text-sm font-medium focus:ring-2 focus:ring-indigo-500 outline-none shadow-sm text-slate-700 placeholder:text-slate-400"
                />
              </div>
              
              <div className="flex flex-wrap items-center gap-3 w-full lg:w-auto">
                <div className="relative">
                  <Calendar className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
                  <select className="pl-10 pr-10 py-3 bg-white border border-gray-200 text-slate-600 text-sm rounded-full focus:ring-2 focus:ring-indigo-500 outline-none shadow-sm cursor-pointer font-bold appearance-none">
                    <option>Last 7 Days</option>
                    <option>Last 30 Days</option>
                    <option>All Time</option>
                  </select>
                  <ChevronDown className="absolute right-4 top-1/2 transform -translate-y-1/2 text-gray-400 pointer-events-none" size={14} />
                </div>
                
                <div className="relative">
                  <UserCheck className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
                  <select className="pl-10 pr-10 py-3 bg-white border border-gray-200 text-slate-600 text-sm rounded-full focus:ring-2 focus:ring-indigo-500 outline-none shadow-sm cursor-pointer font-bold appearance-none">
                    <option>All Operators</option>
                    <option>OP-4492</option>
                    <option>OP-3311</option>
                  </select>
                  <ChevronDown className="absolute right-4 top-1/2 transform -translate-y-1/2 text-gray-400 pointer-events-none" size={14} />
                </div>

                <div className="relative">
                  <ShieldAlert className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={16} />
                  <select className="pl-10 pr-10 py-3 bg-white border border-gray-200 text-slate-600 text-sm rounded-full focus:ring-2 focus:ring-indigo-500 outline-none shadow-sm cursor-pointer font-bold appearance-none">
                    <option>Result: All</option>
                    <option>Positive</option>
                    <option>Negative</option>
                    <option>Inconclusive</option>
                  </select>
                  <ChevronDown className="absolute right-4 top-1/2 transform -translate-y-1/2 text-gray-400 pointer-events-none" size={14} />
                </div>
              </div>
            </div>

            {/* Table */}
            <div className="overflow-x-auto p-2">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="border-b border-gray-100/50 text-xs font-bold text-slate-400 uppercase tracking-wider">
                    <th className="py-5 px-8 whitespace-nowrap">Timestamp</th>
                    <th className="py-5 px-8 whitespace-nowrap">Operator ID</th>
                    <th className="py-5 px-8 whitespace-nowrap">Location</th>
                    <th className="py-5 px-8 whitespace-nowrap text-center">Evidence</th>
                    <th className="py-5 px-8 whitespace-nowrap text-center">Result</th>
                    <th className="py-5 px-8 whitespace-nowrap">Cryptographic Hash</th>
                    <th className="py-5 px-8 whitespace-nowrap text-right">Actions</th>
                  </tr>
                </thead>
                <tbody className="text-sm">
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
                    logs.map((log) => (
                      <tr key={log.id} className="border-b border-slate-100/50 hover:bg-white/60 transition-colors cursor-pointer group">
                        <td className="py-5 px-8 font-bold text-slate-700 whitespace-nowrap">
                          {new Date(log.created_at).toLocaleString()}
                        </td>
                        <td className="py-5 px-8 text-slate-600 font-semibold whitespace-nowrap">
                          {log.operator_id}
                        </td>
                        <td className="py-5 px-8 font-mono text-slate-500 text-xs whitespace-nowrap">
                          {log.latitude ? `${log.latitude.toFixed(4)}° N, ${log.longitude?.toFixed(4)}° E` : 'No GPS'}
                        </td>
                        <td className="py-5 px-8 text-center">
                          {log.image_url ? (
                            <div className="inline-block p-1 bg-white border border-gray-200 rounded-xl shadow-sm transform group-hover:scale-110 transition-transform">
                              <img src={log.image_url} alt="Evidence" className="w-10 h-10 object-cover rounded-lg" />
                            </div>
                          ) : (
                            <span className="text-xs text-slate-400 font-medium">No Image</span>
                          )}
                        </td>
                        <td className="py-5 px-8 text-center whitespace-nowrap">
                          {getStatusBadge(log.presumptive_result)}
                        </td>
                        <td className="py-5 px-8 whitespace-nowrap">
                          <div className="flex items-center gap-3">
                            <span className="font-mono text-xs font-bold text-slate-500 bg-white/80 px-3 py-2 rounded-xl border border-slate-200 shadow-sm">
                              {log.cryptographic_hash?.substring(0, 16)}...
                            </span>
                            <button 
                              onClick={(e) => { e.stopPropagation(); handleCopy(log.cryptographic_hash); }}
                              className="w-8 h-8 rounded-full bg-white shadow-sm flex items-center justify-center text-slate-400 hover:text-indigo-600 hover:scale-110 transition-all"
                              title="Copy Full Hash"
                            >
                              {copiedHash === log.cryptographic_hash ? <Check size={14} className="text-emerald-500" /> : <Copy size={14} />}
                            </button>
                          </div>
                        </td>
                        <td className="py-5 px-8 text-right whitespace-nowrap">
                          <div className="flex flex-col gap-2 items-end">
                            <a href={`/case-logs/${log.id}`} onClick={(e) => e.stopPropagation()} className="text-indigo-600 hover:text-indigo-800 font-bold text-sm transition-colors hover:underline">
                              View Record
                            </a>
                            {log.pdf_url && (
                              <a 
                                href={log.pdf_url} 
                                target="_blank" 
                                rel="noopener noreferrer"
                                onClick={(e) => e.stopPropagation()} 
                                className="text-emerald-600 hover:text-emerald-800 font-bold text-xs transition-colors hover:underline flex items-center gap-1"
                              >
                                <Download size={14} /> 65B Dossier
                              </a>
                            )}
                          </div>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>

            {/* Pagination */}
            <div className="p-6 border-t border-gray-100 flex justify-between items-center text-sm font-semibold text-slate-500 bg-white/40">
              <span className="bg-white px-4 py-2 rounded-full shadow-sm border border-slate-100">Showing {logs.length} entries</span>
              <div className="flex gap-2">
                <button className="w-10 h-10 rounded-full bg-white shadow-sm flex items-center justify-center text-slate-400 hover:text-black hover:scale-105 transition-all disabled:opacity-50" disabled>
                  <ChevronLeft size={18} />
                </button>
                <button className="w-10 h-10 rounded-full bg-indigo-600 shadow-md flex items-center justify-center text-white hover:bg-indigo-500 hover:scale-105 transition-all">
                  <ChevronRight size={18} />
                </button>
              </div>
            </div>

          </div>
        </main>
    </AppLayout>
  );
}
"""

new_content = content[:start_idx] + new_return_block

with open('satyapraman-web/components/CaseLogs.tsx', 'w', encoding='utf-8') as f:
    f.write(new_content)
    print("CaseLogs patched with AppLayout successfully.")
