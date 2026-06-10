"use client";

import { useState } from "react";
import { ArrowLeft, BatteryCharging } from "lucide-react";
import Link from "next/link";

export default function EnergyCalculator() {
  const [power, setPower] = useState("2000");
  const [hours, setHours] = useState("8");
  const [days, setDays] = useState("30");

  const P = parseFloat(power);
  const H = parseFloat(hours);
  const D = parseFloat(days);

  const dailyEnergy = (P * H) / 1000;
  const monthlyEnergy = dailyEnergy * D;
  const yearlyEnergy = dailyEnergy * 365;

  return (
    <div className="max-w-3xl mx-auto animate-fade-in">
      <Link href="/kalkulatory" className="inline-flex items-center gap-1 text-sm text-[var(--color-text-secondary)] hover:text-[var(--color-orange)] mb-4">
        <ArrowLeft size={16} /> Kalkulatory
      </Link>
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-cyan-500 to-blue-600 rounded-xl flex items-center justify-center">
          <BatteryCharging size={22} className="text-white" />
        </div>
        <h1 className="text-2xl font-bold text-[var(--color-text)]">Kalkulator energii elektrycznej</h1>
      </div>
      <div className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl p-6 space-y-4">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          <div>
            <label className="block text-sm font-medium mb-1">Moc urządzenia [W]</label>
            <input type="number" value={power} onChange={(e) => setPower(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Godzin dziennie</label>
            <input type="number" value={hours} onChange={(e) => setHours(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Dni w miesiącu</label>
            <input type="number" value={days} onChange={(e) => setDays(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
        </div>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-3 mt-4">
          <div className="bg-[var(--color-bg)] rounded-lg p-4 text-center">
            <div className="text-sm text-[var(--color-text-secondary)]">Dziennie</div>
            <div className="text-xl font-bold text-[var(--color-text)]">{dailyEnergy.toFixed(2)} kWh</div>
          </div>
          <div className="bg-[var(--color-bg)] rounded-lg p-4 text-center">
            <div className="text-sm text-[var(--color-text-secondary)]">Miesięcznie</div>
            <div className="text-xl font-bold text-[var(--color-orange)]">{monthlyEnergy.toFixed(1)} kWh</div>
          </div>
          <div className="bg-[var(--color-bg)] rounded-lg p-4 text-center">
            <div className="text-sm text-[var(--color-text-secondary)]">Rocznie</div>
            <div className="text-xl font-bold text-[var(--color-orange)]">{yearlyEnergy.toFixed(0)} kWh</div>
          </div>
        </div>
      </div>
    </div>
  );
}
