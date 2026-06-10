"use client";

import { useState } from "react";
import { ArrowLeft } from "lucide-react";
import Link from "next/link";

export default function ResistanceCalculator() {
  const [length, setLength] = useState("100");
  const [section, setSection] = useState("2.5");
  const [material, setMaterial] = useState<"Cu" | "Al">("Cu");
  const [temp, setTemp] = useState("20");

  const rho20 = material === "Cu" ? 0.0175 : 0.028;
  const alpha = material === "Cu" ? 0.00393 : 0.00403;
  const L = parseFloat(length);
  const S = parseFloat(section);
  const T = parseFloat(temp);

  const R20 = (rho20 * L) / S;
  const R = R20 * (1 + alpha * (T - 20));

  return (
    <div className="max-w-3xl mx-auto animate-fade-in">
      <Link href="/kalkulatory" className="inline-flex items-center gap-1 text-sm text-[var(--color-text-secondary)] hover:text-[var(--color-orange)] mb-4">
        <ArrowLeft size={16} /> Kalkulatory
      </Link>
      <h1 className="text-2xl font-bold text-[var(--color-text)] mb-6">Kalkulator rezystancji przewodu</h1>
      <div className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl p-6 space-y-4">
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium mb-1">Materiał</label>
            <select value={material} onChange={(e) => setMaterial(e.target.value as "Cu" | "Al")} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm">
              <option value="Cu">Miedź (Cu)</option>
              <option value="Al">Aluminium (Al)</option>
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Długość [m]</label>
            <input type="number" value={length} onChange={(e) => setLength(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Przekrój [mm²]</label>
            <select value={section} onChange={(e) => setSection(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm">
              {["1.5","2.5","4","6","10","16","25","35","50","70","95","120"].map((s) => <option key={s} value={s}>{s}</option>)}
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Temperatura [°C]</label>
            <input type="number" value={temp} onChange={(e) => setTemp(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
        </div>
        {!isNaN(R) && (
          <div className="mt-6 grid grid-cols-1 md:grid-cols-2 gap-3">
            <div className="bg-[var(--color-bg)] rounded-lg p-4">
              <div className="text-sm text-[var(--color-text-secondary)]">Rezystancja w 20°C</div>
              <div className="text-xl font-bold text-[var(--color-text)]">{R20.toFixed(4)} Ω</div>
            </div>
            <div className="bg-[var(--color-bg)] rounded-lg p-4">
              <div className="text-sm text-[var(--color-text-secondary)]">Rezystancja w {T}°C</div>
              <div className="text-xl font-bold text-[var(--color-orange)]">{R.toFixed(4)} Ω</div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
