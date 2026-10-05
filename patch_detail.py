import re
import sys

file_path = 'satyapraman-web/app/case-logs/[id]/page.tsx'

with open(file_path, 'r', encoding='utf-8') as f:
    content = f.read()

# Add import for AppLayout
if 'import AppLayout' not in content:
    content = content.replace('import { supabase } from "@/lib/supabase";', 'import { supabase } from "@/lib/supabase";\nimport AppLayout from "@/components/AppLayout";\nimport { FileText } from "lucide-react";')

start_idx = content.find('  return (\n    <div className="min-h-screen')
if start_idx == -1:
    print("Could not find start index")
    sys.exit(1)

new_return_block = """  return (
    <AppLayout activeTab="Case Logs">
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
                <img 
                  src={record.image_url} 
                  alt="Reaction Evidence" 
                  className="w-full aspect-[3/4] object-cover rounded-[2rem] border border-gray-100 shadow-sm"
                />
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

            {/* Embedded PDF Viewer (Fills empty space) */}
            <div className="bg-white/80 backdrop-blur-xl rounded-[2.5rem] p-8 shadow-soft border border-white/50 flex-1 flex flex-col min-h-[500px]">
              <h3 className="text-lg font-bold text-slate-800 mb-6 flex items-center gap-2">
                <FileText size={20} className="text-indigo-500" /> Section 65B Digital Dossier Document
              </h3>
              
              <div className="flex-1 bg-slate-100 rounded-[1.5rem] border border-slate-200 overflow-hidden shadow-inner relative">
                {record.pdf_url ? (
                  <iframe 
                    src={record.pdf_url} 
                    className="w-full h-full border-none absolute inset-0"
                    title="Section 65B PDF Dossier"
                  />
                ) : (
                  <div className="w-full h-full flex flex-col items-center justify-center text-slate-400">
                    <FileText size={48} className="mb-4 opacity-50" />
                    <p className="font-bold">PDF generation in progress...</p>
                    <p className="text-sm mt-2">The evidentiary dossier will appear here once signed.</p>
                  </div>
                )}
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

with open(file_path, 'w', encoding='utf-8') as f:
    f.write(new_content)
    print("Detail page patched with AppLayout successfully.")
