"use client";

import { ntcSensorData, pt100Data, thermocoupleData } from "@/data/field-tools";
import { Thermometer, ArrowLeft } from "lucide-react";
import Link from "next/link";
import { useState } from "react";

export default function SensorTablesPage() {
  const [activeTab, setActiveTab] = useState<"ntc" | "pt100" | "thermocouple">("ntc");

  const tabs = [
    { key: "ntc" as const, label: "NTC 10kΩ" },
    { key: "pt100" as const, label: "Pt100 / Pt1000" },
    { key: "thermocouple" as const, label: "Termopary K/J/T/E" },
  ];

  return (
    <div className="max-w-5xl mx-auto animate-fade-in">
      <Link href="/narzedzia" className="inline-flex items-center gap-1 text-sm text-[var(--color-text-secondary)] hover:text-[var(--color-orange)] mb-4">
        <ArrowLeft size={16} /> Narzędzia
      </Link>
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-purple-500 to-violet-600 rounded-xl flex items-center justify-center">
          <Thermometer size={22} className="text-white" />
        </div>
        <h1 className="text-2xl font-bold text-[var(--color-text)]">Tabele czujników temperatury</h1>
      </div>

      <div className="flex gap-2 mb-4">
        {tabs.map((tab) => (
          <button key={tab.key} onClick={() => setActiveTab(tab.key)} className={`px-4 py-2 rounded-lg text-sm transition-colors ${activeTab === tab.key ? "bg-[var(--color-orange)] text-white" : "bg-[var(--color-card)] border border-[var(--color-border)]"}`}>
            {tab.label}
          </button>
        ))}
      </div>

      <div className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl overflow-hidden">
        {activeTab === "ntc" && (
          <>
            <div className="p-4 bg-[var(--color-navy)] text-white">
              <h2 className="font-semibold">Czujnik NTC 10kΩ – Rezystancja vs Temperatura</h2>
              <p className="text-sm text-white/70">Typowy czujnik HVAC (β≈3950K)</p>
            </div>
            <table className="w-full text-sm">
              <thead><tr className="bg-[var(--color-bg)]"><th className="p-3 text-left">Temperatura [°C]</th><th className="p-3 text-left">Rezystancja [Ω]</th></tr></thead>
              <tbody>
                {ntcSensorData.map((d) => (
                  <tr key={d.temperature} className="border-t border-[var(--color-border)] hover:bg-[var(--color-bg)]">
                    <td className="p-3 font-medium">{d.temperature}°C</td>
                    <td className="p-3 text-[var(--color-orange)] font-mono">{d.resistance.toLocaleString()} Ω</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </>
        )}

        {activeTab === "pt100" && (
          <>
            <div className="p-4 bg-[var(--color-navy)] text-white">
              <h2 className="font-semibold">Pt100 – Tabela RTD (Rezystancja vs Temperatura)</h2>
              <p className="text-sm text-white/70">α=0.00385, R₀=100Ω (Pt1000: ×10)</p>
            </div>
            <table className="w-full text-sm">
              <thead><tr className="bg-[var(--color-bg)]"><th className="p-3 text-left">Temperatura [°C]</th><th className="p-3 text-left">Pt100 [Ω]</th><th className="p-3 text-left">Pt1000 [Ω]</th></tr></thead>
              <tbody>
                {pt100Data.map((d) => (
                  <tr key={d.temperature} className="border-t border-[var(--color-border)] hover:bg-[var(--color-bg)]">
                    <td className="p-3 font-medium">{d.temperature}°C</td>
                    <td className="p-3 text-[var(--color-orange)] font-mono">{d.resistance.toFixed(2)} Ω</td>
                    <td className="p-3 text-blue-600 font-mono">{(d.resistance * 10).toFixed(1)} Ω</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </>
        )}

        {activeTab === "thermocouple" && (
          <>
            <div className="p-4 bg-[var(--color-navy)] text-white">
              <h2 className="font-semibold">Termopary – Napięcie [mV] vs Temperatura [°C]</h2>
              <p className="text-sm text-white/70">Odniesienie: 0°C (złącze odniesienia)</p>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="bg-[var(--color-bg)]">
                    <th className="p-3 text-left">Temp. [°C]</th>
                    <th className="p-3 text-left">Typ K [mV]</th>
                    <th className="p-3 text-left">Typ J [mV]</th>
                    <th className="p-3 text-left">Typ T [mV]</th>
                    <th className="p-3 text-left">Typ E [mV]</th>
                  </tr>
                </thead>
                <tbody>
                  {thermocoupleData.K.map((d, i) => (
                    <tr key={d.temperature} className="border-t border-[var(--color-border)] hover:bg-[var(--color-bg)]">
                      <td className="p-3 font-medium">{d.temperature}°C</td>
                      <td className="p-3 font-mono text-[var(--color-orange)]">{d.voltage.toFixed(3)}</td>
                      <td className="p-3 font-mono text-blue-600">{thermocoupleData.J[i]?.voltage.toFixed(3) ?? "—"}</td>
                      <td className="p-3 font-mono text-green-600">{thermocoupleData.T[i]?.voltage.toFixed(3) ?? "—"}</td>
                      <td className="p-3 font-mono text-purple-600">{thermocoupleData.E[i]?.voltage.toFixed(3) ?? "—"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </>
        )}
      </div>
    </div>
  );
}
