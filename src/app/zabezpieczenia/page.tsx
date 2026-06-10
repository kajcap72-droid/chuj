"use client";

import { useState } from "react";
import { protectionDevices, protectionTypes } from "@/data/protection";
import { Shield, Filter, ChevronDown, ChevronUp, AlertTriangle } from "lucide-react";

export default function ProtectionDevicesPage() {
  const [selectedType, setSelectedType] = useState("all");
  const [expandedDevice, setExpandedDevice] = useState<string | null>(null);

  const filtered = selectedType === "all" ? protectionDevices : protectionDevices.filter((d) => d.type === selectedType);

  return (
    <div className="max-w-5xl mx-auto animate-fade-in">
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-red-500 to-rose-600 rounded-xl flex items-center justify-center">
          <Shield size={22} className="text-white" />
        </div>
        <div>
          <h1 className="text-2xl font-bold text-[var(--color-text)]">Baza zabezpieczeń</h1>
          <p className="text-sm text-[var(--color-text-secondary)]">Wyłączniki nadprądowe, RCD, ograniczniki przepięć</p>
        </div>
      </div>

      <div className="flex items-center gap-2 mb-6 flex-wrap">
        <Filter size={16} className="text-[var(--color-text-secondary)]" />
        <button onClick={() => setSelectedType("all")} className={`px-3 py-1.5 rounded-lg text-sm transition-colors ${selectedType === "all" ? "bg-[var(--color-orange)] text-white" : "bg-[var(--color-card)] border border-[var(--color-border)] hover:border-[var(--color-orange)]"}`}>
          Wszystkie
        </button>
        {protectionTypes.map((t) => (
          <button key={t} onClick={() => setSelectedType(t)} className={`px-3 py-1.5 rounded-lg text-sm transition-colors ${selectedType === t ? "bg-[var(--color-orange)] text-white" : "bg-[var(--color-card)] border border-[var(--color-border)] hover:border-[var(--color-orange)]"}`}>
            {t}
          </button>
        ))}
      </div>

      <div className="space-y-3">
        {filtered.map((device) => (
          <div key={device.id} className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl overflow-hidden card-hover">
            <div className="flex items-center gap-4 p-4 cursor-pointer" onClick={() => setExpandedDevice(expandedDevice === device.id ? null : device.id)}>
              <div className="w-14 h-14 bg-gradient-to-br from-red-500 to-rose-600 rounded-xl flex items-center justify-center flex-shrink-0">
                <span className="text-white font-bold text-sm">{device.subtype}</span>
              </div>
              <div className="flex-1 min-w-0">
                <span className="text-xs px-2 py-0.5 rounded-full bg-red-100 dark:bg-red-900/30 text-red-700 dark:text-red-300">{device.type}</span>
                <h3 className="font-semibold text-[var(--color-text)] mt-1">{device.name}</h3>
                <p className="text-sm text-[var(--color-text-secondary)] truncate">{device.application.slice(0, 100)}...</p>
              </div>
              {expandedDevice === device.id ? <ChevronUp size={20} /> : <ChevronDown size={20} />}
            </div>
            {expandedDevice === device.id && (
              <div className="px-4 pb-4 border-t border-[var(--color-border)] pt-4 animate-fade-in space-y-3">
                <div className="bg-[var(--color-bg)] rounded-lg p-3">
                  <div className="text-xs font-medium text-[var(--color-text-secondary)] mb-1">Zastosowanie</div>
                  <div className="text-sm text-[var(--color-text)]">{device.application}</div>
                </div>
                <div className="bg-[var(--color-bg)] rounded-lg p-3">
                  <div className="text-xs font-medium text-[var(--color-text-secondary)] mb-1">Zasada działania</div>
                  <div className="text-sm text-[var(--color-text)]">{device.principle}</div>
                </div>
                <div className="bg-[var(--color-bg)] rounded-lg p-3">
                  <div className="text-xs font-medium text-[var(--color-text-secondary)] mb-1">Schemat podłączenia</div>
                  <div className="text-sm text-[var(--color-text)]">{device.connectionDiagram}</div>
                </div>
                <div className="bg-amber-50 dark:bg-amber-900/20 border border-amber-200 dark:border-amber-800 rounded-lg p-3">
                  <div className="flex items-center gap-2 text-amber-700 dark:text-amber-400 text-xs font-medium mb-2">
                    <AlertTriangle size={14} /> Najczęstsze błędy montażowe
                  </div>
                  <ul className="space-y-1">
                    {device.commonMistakes.map((mistake, i) => (
                      <li key={i} className="text-sm text-[var(--color-text)] flex items-start gap-2">
                        <span className="text-amber-500 mt-1">•</span> {mistake}
                      </li>
                    ))}
                  </ul>
                </div>
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
