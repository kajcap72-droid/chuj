"use client";

import { useState } from "react";
import { Cable, ArrowLeft } from "lucide-react";
import Link from "next/link";

const baseCapacity: Record<string, number> = {
  "1.5": 17.5, "2.5": 24, "4": 32, "6": 41, "10": 57, "16": 76, "25": 101, "35": 125, "50": 151, "70": 192, "95": 232, "120": 269,
};

const methodFactors: Record<string, number> = {
  A1: 0.87, A2: 0.81, B1: 1.0, B2: 0.93, C: 1.07, D1: 1.04, D2: 0.96, E: 1.16, F: 1.22, G: 1.31,
};

const tempFactors: Record<string, number> = {
  "10": 1.22, "15": 1.17, "20": 1.12, "25": 1.06, "30": 1.0, "35": 0.94, "40": 0.87, "45": 0.79, "50": 0.71, "55": 0.61, "60": 0.50,
};

const groupFactors: Record<string, number> = {
  "1": 1.0, "2": 0.80, "3": 0.70, "4": 0.65, "5": 0.60, "6": 0.57, "7": 0.54, "8": 0.52, "9": 0.50,
};

export default function CurrentCapacityCalculator() {
  const [section, setSection] = useState("2.5");
  const [method, setMethod] = useState("B1");
  const [temp, setTemp] = useState("30");
  const [groupCount, setGroupCount] = useState("1");

  const base = baseCapacity[section] || 24;
  const mf = methodFactors[method] || 1;
  const tf = tempFactors[temp] || 1;
  const gf = groupFactors[groupCount] || 1;
  const result = base * mf * tf * gf;

  return (
    <div className="max-w-3xl mx-auto animate-fade-in">
      <Link href="/kalkulatory" className="inline-flex items-center gap-1 text-sm text-[var(--color-text-secondary)] hover:text-[var(--color-orange)] mb-4">
        <ArrowLeft size={16} /> Kalkulatory
      </Link>
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-blue-500 to-indigo-600 rounded-xl flex items-center justify-center">
          <Cable size={22} className="text-white" />
        </div>
        <h1 className="text-2xl font-bold text-[var(--color-text)]">Kalkulator obciążalności przewodów</h1>
      </div>

      <div className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl p-6 space-y-4">
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">Przekrój przewodu [mm²]</label>
            <select value={section} onChange={(e) => setSection(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm">
              {Object.keys(baseCapacity).map((s) => <option key={s} value={s}>{s} mm²</option>)}
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">Sposób ułożenia</label>
            <select value={method} onChange={(e) => setMethod(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm">
              <option value="A1">A1 – w rurce w ścianie izolowanej</option>
              <option value="A2">A2 – w rurce w ścianie murowanej</option>
              <option value="B1">B1 – w rurce na ścianie</option>
              <option value="B2">B2 – w kanale kablowym</option>
              <option value="C">C – bezpośrednio na ścianie</option>
              <option value="D1">D1 – w ziemi (w rurce)</option>
              <option value="D2">D2 – w ziemi (bezpośrednio)</option>
              <option value="E">E – na drabince kablowej</option>
              <option value="F">F – na korytkach perforowanych</option>
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">Temperatura otoczenia [°C]</label>
            <select value={temp} onChange={(e) => setTemp(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm">
              {Object.keys(tempFactors).map((t) => <option key={t} value={t}>{t}°C (wsp. {tempFactors[t]})</option>)}
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">Liczba obwodów w wiązce</label>
            <select value={groupCount} onChange={(e) => setGroupCount(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm">
              {Object.keys(groupFactors).map((g) => <option key={g} value={g}>{g} {g === "1" ? "(bez redukcji)" : `(wsp. ${groupFactors[g]})`}</option>)}
            </select>
          </div>
        </div>

        <div className="mt-6 space-y-3">
          <h3 className="font-semibold text-[var(--color-text)] text-lg">Wyniki:</h3>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            <div className="bg-[var(--color-bg)] rounded-lg p-4">
              <div className="text-sm text-[var(--color-text-secondary)]">Bazowa obciążalność (B1, 30°C, 1 obwód)</div>
              <div className="text-xl font-bold text-[var(--color-text)]">{base} A</div>
            </div>
            <div className="bg-[var(--color-bg)] rounded-lg p-4">
              <div className="text-sm text-[var(--color-text-secondary)]">Skorygowana obciążalność</div>
              <div className="text-2xl font-bold text-[var(--color-orange)]">{result.toFixed(1)} A</div>
            </div>
          </div>
          <div className="bg-[var(--color-bg)] rounded-lg p-4 text-sm text-[var(--color-text-secondary)]">
            <strong>Obliczenie:</strong> {base} × {mf} (sposób) × {tf} (temp.) × {gf} (grupa) = <strong>{result.toFixed(1)} A</strong>
          </div>
        </div>
      </div>
    </div>
  );
}
