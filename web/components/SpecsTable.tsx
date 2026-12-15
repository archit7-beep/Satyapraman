import { Server, Smartphone, Database, FlaskConical } from "lucide-react";

export default function SpecsTable() {
  const specs = [
    {
      category: "Platform Architecture",
      icon: <Smartphone size={20} className="text-slate-400" />,
      items: [
        { label: "Environment", value: "Native Android 100% Standalone (Air-Gapped)" },
        { label: "UI Framework", value: "Kotlin 2.0 + Jetpack Compose" },
        { label: "Deployment", value: "Direct APK Sideload (MDM Compatible)" }
      ]
    },
    {
      category: "Optical & Sensor Pipeline",
      icon: <Server size={20} className="text-slate-400" />,
      items: [
        { label: "Camera Engine", value: "CameraX 1.4 API" },
        { label: "Computer Vision", value: "OpenCV Android SDK 4.10" },
        { label: "Color Space", value: "CIE 1976 L*a*b* (D65 Illuminant)" },
        { label: "Distance Metric", value: "CIEDE2000 (ΔE00)" }
      ]
    },
    {
      category: "Security & Evidence",
      icon: <Database size={20} className="text-slate-400" />,
      items: [
        { label: "Local Repository", value: "Room Database + SQLCipher (AES-256)" },
        { label: "Hardware Root of Trust", value: "Android StrongBox Keymaster (TEE)" },
        { label: "Cryptographic Seal", value: "ECDSA P-256 Signature" },
        { label: "Court Compliance", value: "Section 63(4)(c) BSA PDF Generator" }
      ]
    },
    {
      category: "Supported Field Kits",
      icon: <FlaskConical size={20} className="text-slate-400" />,
      items: [
        { label: "Alkaloids / Opiates", value: "Marquis Reagent" },
        { label: "Cocaine base/HCl", value: "Scott Modified Reagent" },
        { label: "Cannabinoids", value: "Duquenois-Levine Reagent" },
        { label: "Amphetamines", value: "Mandelin Reagent" }
      ]
    }
  ];

  return (
    <section id="specs" className="py-20 px-4 bg-[#0F172A] border-t border-[#334155]">
      <div className="max-w-7xl mx-auto">
        <div className="mb-12 text-center">
          <h2 className="text-3xl font-bold text-white mb-4">Technical Specifications</h2>
          <p className="text-slate-400 max-w-2xl mx-auto">
            System internals optimized for low-end devices and absolute data sovereignty.
          </p>
        </div>
        
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
          {specs.map((spec, idx) => (
            <div key={idx} className="bg-slate-900/50 rounded-xl border border-slate-800 overflow-hidden">
              <div className="bg-slate-800/80 px-6 py-4 border-b border-slate-700 flex items-center gap-3">
                {spec.icon}
                <h3 className="font-bold text-white">{spec.category}</h3>
              </div>
              <div className="p-0">
                <table className="w-full text-sm text-left">
                  <tbody>
                    {spec.items.map((item, itemIdx) => (
                      <tr key={itemIdx} className="border-b border-slate-800/50 last:border-0 hover:bg-slate-800/30 transition-colors">
                        <td className="px-6 py-4 font-medium text-slate-400 w-1/3">{item.label}</td>
                        <td className="px-6 py-4 text-slate-200 font-mono text-xs">{item.value}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}
