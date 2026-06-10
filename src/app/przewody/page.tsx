"use client";

import { useState } from "react";
import { cables, cableTypes } from "@/data/cables";
import { Cable, Filter, ChevronDown, ChevronUp } from "lucide-react";

export default function CablesPage() {
  const [selectedType, setSelectedType] = useState("all");
  const [expandedCable, setExpandedCable] = useState<string | null>(null);

  const filtered = selectedType === "all" ? cables : cables.filter((c) => c.type === selectedType);

  return (
    <div className="max-w-5xl mx-auto animate-fade-in">
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-purple-500 to-violet-600 rounded-xl flex items-center justify-center">
          <Cable size={22} className="text-white" />
        </div>
        <div>
          <h1 className="text-2xl font-bold text-[var(--color-text)]">Baza przewodów i kabli</h1>
          <p className="text-sm text-[var(--color-text-secondary)]">Katalog przewodów instalacyjnych, energetycznych i przemysłowych</p>
        </div>
      </div>

      <div className="flex items-center gap-2 mb-6 flex-wrap">
        <Filter size={16} className="text-[var(--color-text-secondary)]" />
        <button onClick={() => setSelectedType("all")} className={`px-3 py-1.5 rounded-lg text-sm transition-colors ${selectedType === "all" ? "bg-[var(--color-orange)] text-white" : "bg-[var(--color-card)] border border-[var(--color-border)] hover:border-[var(--color-orange)]"}`}>
          Wszystkie
        </button>
        {cableTypes.map((t) => (
          <button key={t} onClick={() => setSelectedType(t)} className={`px-3 py-1.5 rounded-lg text-sm transition-colors ${selectedType === t ? "bg-[var(--color-orange)] text-white" : "bg-[var(--color-card)] border border-[var(--color-border)] hover:border-[var(--color-orange)]"}`}>
            {t}
          </button>
        ))}
      </div>

      <div className="space-y-3">
        {filtered.map((cable) => (
          <div key={cable.id} className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl overflow-hidden card-hover">
            <div className="flex items-center gap-4 p-4 cursor-pointer" onClick={() => setExpandedCable(expandedCable === cable.id ? null : cable.id)}>
              <div className="w-16 h-16 bg-gradient-to-br from-purple-500 to-violet-600 rounded-xl flex items-center justify-center flex-shrink-0">
                <span className="text-white font-bold text-xs text-center leading-tight">{cable.name}</span>
              </div>
              <div className="flex-1 min-w-0">
                <span className="text-xs px-2 py-0.5 rounded-full bg-purple-100 dark:bg-purple-900/30 text-purple-700 dark:text-purple-300">{cable.type}</span>
                <h3 className="font-semibold text-[var(--color-text)] mt-1">{cable.name}</h3>
                <p className="text-sm text-[var(--color-text-secondary)] truncate">{cable.application}</p>
              </div>
              {expandedCable === cable.id ? <ChevronUp size={20} /> : <ChevronDown size={20} />}
            </div>
            {expandedCable === cable.id && (
              <div className="px-4 pb-4 border-t border-[var(--color-border)] pt-4 animate-fade-in">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-3 text-sm">
                  {[
                    { label: "Zastosowanie", value: cable.application },
                    { label: "Budowa", value: cable.construction },
                    { label: "Zakres temperatur", value: cable.tempRange },
                    { label: "Napięcie znamionowe", value: cable.ratedVoltage },
                    { label: "Obciążalność", value: cable.currentCapacity },
                  ].map((field) => (
                    <div key={field.label} className="bg-[var(--color-bg)] rounded-lg p-3">
                      <div className="text-xs font-medium text-[var(--color-text-secondary)] mb-1">{field.label}</div>
                      <div className="text-[var(--color-text)]">{field.value}</div>
                    </div>
                  ))}
                  <div className="bg-[var(--color-bg)] rounded-lg p-3 md:col-span-2">
                    <div className="text-xs font-medium text-[var(--color-text-secondary)] mb-1">Dostępne przekroje [mm²]</div>
                    <div className="flex flex-wrap gap-1 mt-1">
                      {cable.availableSections.map((s) => (
                        <span key={s} className="px-2 py-1 bg-[var(--color-card)] border border-[var(--color-border)] rounded text-xs font-medium">{s}</span>
                      ))}
                    </div>
                  </div>
                </div>
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
