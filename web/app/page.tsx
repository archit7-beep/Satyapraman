"use client";

import React, { useState } from "react";
import { Download } from "lucide-react";

const LoginPage = () => {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");

  const handleLogin = (e: React.FormEvent) => {
    e.preventDefault();
    if (password === "admin") {
      sessionStorage.setItem("satyapraman_auth", "true");
      window.location.href = "/dashboard";
    } else {
      setError("Invalid password. Use 'admin'");
    }
  };

  return (
    <div className="flex flex-col md:flex-row min-h-screen bg-white font-sans overflow-hidden">
      
      {/* LEFT SIDE: Vibrant Gradient & Branding */}
      <div className="relative w-full md:w-1/2 min-h-screen flex flex-col justify-center items-center p-12 overflow-hidden" 
           style={{ background: 'linear-gradient(135deg, #fcddec 0%, #06b6d4 50%, #3b82f6 100%)' }}>
        
        {/* Subtle Grid Overlay */}
        <div className="absolute bottom-0 left-0 w-full h-1/2 opacity-10 pointer-events-none" 
             style={{ backgroundImage: 'linear-gradient(rgba(255,255,255,0.5) 1px, transparent 1px), linear-gradient(90deg, rgba(255,255,255,0.5) 1px, transparent 1px)', backgroundSize: '20px 20px' }}>
        </div>

        {/* Central Logo */}
        <div className="z-10 flex flex-col items-center">
          <div className="w-24 h-24 rounded-full bg-white flex items-center justify-center shadow-[0_0_40px_rgba(255,255,255,0.8)] mb-6 border-[3px] border-white/40 backdrop-blur-md relative">
            <div className="absolute inset-0 bg-gradient-to-tr from-cyan-300 to-purple-300 rounded-full opacity-80"></div>
            {/* Sparkle Icon */}
            <svg viewBox="0 0 24 24" className="w-12 h-12 text-black z-10" fill="currentColor">
              <path d="M12 2L14.4 9.6L22 12L14.4 14.4L12 22L9.6 14.4L2 12L9.6 9.6L12 2Z" />
            </svg>
            <div className="absolute bottom-4 right-4 w-2 h-2 bg-black rounded-full z-10"></div>
          </div>
          <h1 className="text-3xl font-normal text-white tracking-widest uppercase mb-6">Satyapraman</h1>
          <a href="/satyapraman-release.apk" download className="flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-black bg-white/90 hover:bg-white px-5 py-2.5 rounded-full transition-all shadow-[0_4px_20px_rgba(0,0,0,0.1)] hover:shadow-[0_4px_25px_rgba(0,0,0,0.15)] group backdrop-blur-sm">
            <Download size={14} className="group-hover:translate-y-0.5 transition-transform" /> Download APK
          </a>
        </div>

        {/* Bottom Taglines */}
        <div className="z-10 absolute bottom-12 left-0 right-0 mx-auto text-center w-full max-w-sm px-6">
          <h2 className="text-3xl font-bold text-white mb-4">
            SECURE. <span className="text-cyan-300">VERIFY.</span> CONVICT.
          </h2>
          <p className="text-white/80 text-[10px] font-bold uppercase tracking-wide leading-relaxed">
            Satyapraman is your gateway<br/>
            to digital evidentiary verification and compliance.<br/>
            Start verifying today and advance justice.
          </p>
        </div>
      </div>

      {/* RIGHT SIDE: Login Form */}
      <div className="w-full md:w-1/2 flex items-center justify-center p-8 lg:p-24 bg-white relative">
        <div className="w-full max-w-md flex flex-col">
          
          <div className="mb-12">
            <h2 className="text-3xl font-medium text-slate-800 tracking-tight">WELCOME BACK TO</h2>
            <h1 className="text-4xl font-bold tracking-tight mb-3 uppercase" 
                style={{ background: 'linear-gradient(to right, #06b6d4, #c084fc)', WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent' }}>
              SATYAPRAMAN
            </h1>
            <p className="text-xs font-bold text-slate-500 uppercase tracking-wide">Enter your credentials to continue.</p>
          </div>

          <form onSubmit={handleLogin} className="flex flex-col gap-6">
            
            <div className="flex flex-col gap-2">
              <label className="text-xs font-bold text-slate-500 uppercase">Email</label>
              <input 
                type="text" 
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="ENTER YOUR EMAIL" 
                className="w-full bg-[#f4f4f5] border-none rounded-xl py-4 px-5 text-sm font-bold text-slate-700 placeholder:text-slate-300 focus:outline-none focus:ring-2 focus:ring-cyan-400 transition-all"
              />
            </div>

            <div className="flex flex-col gap-2">
              <label className="text-xs font-bold text-slate-500 uppercase">Password</label>
              <input 
                type="password" 
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="ENTER YOUR PASSWORD" 
                className="w-full bg-[#f4f4f5] border-none rounded-xl py-4 px-5 text-sm font-bold text-slate-700 placeholder:text-slate-300 focus:outline-none focus:ring-2 focus:ring-cyan-400 transition-all"
              />
            </div>

            <div className="flex justify-between items-center mb-2 mt-1">
              <label className="flex items-center gap-2 cursor-pointer group">
                <div className="w-5 h-5 rounded-md bg-[#0ea5e9] flex items-center justify-center">
                  <svg className="w-3 h-3 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="3" d="M5 13l4 4L19 7"></path></svg>
                </div>
                <span className="text-[11px] font-bold text-slate-700 uppercase">Remember Me</span>
              </label>
              <a href="#" className="text-[11px] font-bold text-[#0ea5e9] hover:underline uppercase">Forgot Password?</a>
            </div>

            {error && <p className="text-red-500 text-xs font-bold text-center">{error}</p>}

            <button type="submit" className="w-full py-4 rounded-full text-white font-bold text-sm shadow-[0_8px_20px_rgba(14,165,233,0.3)] hover:scale-[1.02] transition-transform"
                    style={{ background: 'linear-gradient(to right, #0284c7, #0ea5e9)' }}>
              LOG IN
            </button>

            <div className="relative flex items-center justify-center my-4">
              <div className="absolute inset-0 flex items-center"><div className="w-full border-t border-gray-200"></div></div>
              <div className="relative bg-white px-4 text-[10px] font-bold text-slate-300 uppercase">Demo fill</div>
            </div>

            <button 
              type="button"
              onClick={() => {
                setEmail("inspector@ncb.gov.in");
                setPassword("admin");
              }}
              className="w-full py-4 rounded-xl bg-[#f4f4f5] text-slate-700 font-bold text-sm hover:bg-gray-200 transition-colors flex items-center justify-center gap-3 uppercase tracking-wider shadow-sm"
            >
              <span className="w-2 h-2 rounded-full bg-emerald-400 shadow-[0_0_8px_rgba(52,211,153,0.8)] animate-pulse"></span>
              Inspector
            </button>

            <p className="text-center text-[10px] font-bold text-slate-400 uppercase mt-4">
              Don't have an account? <a href="#" className="text-[#0ea5e9] hover:underline">Register</a>
            </p>
          </form>

          <p className="text-center text-[9px] font-bold text-slate-400 mt-auto uppercase leading-loose pt-12">
            By continuing and signing in, you agree<br/>
            to Satyapraman <a href="#" className="underline">Terms & Conditions</a> and <a href="#" className="underline">Privacy Policy</a>.
          </p>

        </div>
      </div>

    </div>
  );
};

export default LoginPage;
