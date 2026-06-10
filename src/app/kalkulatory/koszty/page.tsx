"use client";

import { useState } from "react";
import { ArrowLeft, Coins } from "lucide-react";
import Link from "next/link";

export default function CostCalculator() {
  const [power, setPower] = useState("2000");
  const [hours, setHours] = useState("8");
  const [days, setDays] = useState("30");
  const [price, setPrice] = useState("0.85");

  const P = parseFloat(power);
  const H = parseFloat(hours);
  const D = parseFloat(days);
  const pricePerKwh = parseFloat(price);

  const monthly = (P * H * D * pricePerKwh) / 1000;
  const yearly = (P * H * 365 * pricePerKwh) / 1000;
  const monthlyKwh = (P * H * D) / 1000;

  return (
    <div className="max-w-3xl mx-auto animate-fade-in">
      <Link href="/kalkulatory" className="inline-flex items-center gap-1 text-sm text-[var(--color-text-secondary)] hover:text-[var(--color-orange)] mb-4">
        <ArrowLeft size={16} /> Kalkulatory
      </Link>
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-amber-500 to-orange-600 rounded-xl flex items-center justify-center">
          <Coins size={22} className="text-white" />
        </div>
        <h1 className="text-2xl font-bold text-[var(--color-text)]">Kalkulator kosztów energii</h1>
      </div>
      <div className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl p-6 space-y-4">
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium mb-1">Moc [W]</label>
            <input type="number" value={power} onChange={(e) => setPower(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Cena za kWh [PLN]</label>
            <input type="number" step="0.01" value={price} onChange={(e) => setPrice(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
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
            <div className="text-sm text-[var(--color-text-secondary)]">Zużycie / miesiąc</div>
            <div className="text-xl font-bold text-[var(--color-text)]">{monthlyKwh.toFixed(1)} kWh</div>
          </div>
          <div className="bg-[var(--color-bg)] rounded-lg p-4 text-center">
            <div className="text-sm text-[var(--color-text-secondary)]">Koszt / miesiąc</div>
            <div className="text-2xl font-bold text-[var(--color-orange)]">{monthly.toFixed(2)} PLN</div>
          </div>
          <div className="bg-[var(--color-bg)] rounded-lg p-4 text-center">
            <div className="text-sm text-[var(--color-text-secondary)]">Koszt / rok</div>
            <div className="text-2xl font-bold text-[var(--color-orange)]">{yearly.toFixed(0)} PLN</div>
          </div>
        </div>
      </div>
    </div>
  );
}
