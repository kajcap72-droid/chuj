"use client";

import { useState } from "react";
import { Gauge, ArrowLeft } from "lucide-react";
import Link from "next/link";

export default function PowerCalculator() {
  const [phases, setPhases] = useState<"1" | "3">("1");
  const [voltage, setVoltage] = useState("230");
  const [current, setCurrent] = useState("10");
  const [cosfi, setCosfi] = useState("0.85");

  const U = parseFloat(voltage);
  const I = parseFloat(current);
  const cf = parseFloat(cosfi);

  const apparent = phases === "1" ? U * I : Math.sqrt(3) * U * I;
  const active = apparent * cf;
  const reactive = apparent * Math.sqrt(1 - cf * cf);

  return (
    <div className="max-w-3xl mx-auto animate-fade-in">
      <Link href="/kalkulatory" className="inline-flex items-center gap-1 text-sm text-[var(--color-text-secondary)] hover:text-[var(--color-orange)] mb-4">
        <ArrowLeft size={16} /> Kalkulatory
      </Link>
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-emerald-500 to-teal-600 rounded-xl flex items-center justify-center">
          <Gauge size={22} className="text-white" />
        </div>
        <h1 className="text-2xl font-bold text-[var(--color-text)]">Kalkulator mocy</h1>
      </div>

      <div className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl p-6 space-y-4">
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">Układ fazowy</label>
            <select value={phases} onChange={(e) => { setPhases(e.target.value as "1" | "3"); setVoltage(e.target.value === "3" ? "400" : "230"); }} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm">
              <option value="1">Jednofazowy (230V)</option>
              <option value="3">Trójfazowy (400V)</option>
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">Napięcie [V]</label>
            <input type="number" value={voltage} onChange={(e) => setVoltage(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">Prąd [A]</label>
            <input type="number" value={current} onChange={(e) => setCurrent(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">Współczynnik mocy (cosφ)</label>
            <input type="number" step="0.01" min="0.1" max="1" value={cosfi} onChange={(e) => setCosfi(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
        </div>

        {!isNaN(active) && (
          <div className="mt-6 space-y-3">
            <h3 className="font-semibold text-[var(--color-text)] text-lg">Wyniki:</h3>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
              <div className="bg-[var(--color-bg)] rounded-lg p-4 text-center">
                <div className="text-sm text-[var(--color-text-secondary)]">Moc czynna (P)</div>
                <div className="text-2xl font-bold text-green-600">{active.toFixed(0)} W</div>
                <div className="text-xs text-[var(--color-text-secondary)]">{(active / 1000).toFixed(2)} kW</div>
              </div>
              <div className="bg-[var(--color-bg)] rounded-lg p-4 text-center">
                <div className="text-sm text-[var(--color-text-secondary)]">Moc bierna (Q)</div>
                <div className="text-2xl font-bold text-amber-600">{reactive.toFixed(0)} var</div>
                <div className="text-xs text-[var(--color-text-secondary)]">{(reactive / 1000).toFixed(2)} kvar</div>
              </div>
              <div className="bg-[var(--color-bg)] rounded-lg p-4 text-center">
                <div className="text-sm text-[var(--color-text-secondary)]">Moc pozorna (S)</div>
                <div className="text-2xl font-bold text-[var(--color-orange)]">{apparent.toFixed(0)} VA</div>
                <div className="text-xs text-[var(--color-text-secondary)]">{(apparent / 1000).toFixed(2)} kVA</div>
              </div>
            </div>
            <div className="bg-[var(--color-bg)] rounded-lg p-4 text-sm text-[var(--color-text-secondary)]">
              <strong>Wzory:</strong><br />
              {phases === "1" ? "S = U × I" : "S = √3 × U × I"} = {apparent.toFixed(0)} VA<br />
              P = S × cosφ = {active.toFixed(0)} W<br />
              Q = S × sinφ = {reactive.toFixed(0)} var<br />
              Trójkąt mocy: S² = P² + Q²
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
