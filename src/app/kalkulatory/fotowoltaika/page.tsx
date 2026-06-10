"use client";

import { useState } from "react";
import { ArrowLeft, Sun } from "lucide-react";
import Link from "next/link";

export default function PVCalculator() {
  const [peakPower, setPeakPower] = useState("10");
  const [yield_, setYield] = useState("1050");
  const [selfConsumption, setSelfConsumption] = useState("30");
  const [investmentCost, setInvestmentCost] = useState("45000");
  const [electricityPrice, setElectricityPrice] = useState("0.85");
  const [feedInPrice, setFeedInPrice] = useState("0.40");

  const kWp = parseFloat(peakPower);
  const yieldPerKwp = parseFloat(yield_);
  const selfPct = parseFloat(selfConsumption) / 100;
  const cost = parseFloat(investmentCost);
  const ep = parseFloat(electricityPrice);
  const fip = parseFloat(feedInPrice);

  const yearlyProduction = kWp * yieldPerKwp;
  const selfConsumed = yearlyProduction * selfPct;
  const exported = yearlyProduction * (1 - selfPct);
  const yearlySavings = selfConsumed * ep + exported * fip;
  const paybackYears = cost / yearlySavings;
  const roi25 = yearlySavings * 25 - cost;

  return (
    <div className="max-w-3xl mx-auto animate-fade-in">
      <Link href="/kalkulatory" className="inline-flex items-center gap-1 text-sm text-[var(--color-text-secondary)] hover:text-[var(--color-orange)] mb-4">
        <ArrowLeft size={16} /> Kalkulatory
      </Link>
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-yellow-500 to-amber-600 rounded-xl flex items-center justify-center">
          <Sun size={22} className="text-white" />
        </div>
        <h1 className="text-2xl font-bold text-[var(--color-text)]">Kalkulator fotowoltaiczny</h1>
      </div>
      <div className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl p-6 space-y-4">
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium mb-1">Moc instalacji [kWp]</label>
            <input type="number" step="0.5" value={peakPower} onChange={(e) => setPeakPower(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Uzysk roczny [kWh/kWp]</label>
            <input type="number" value={yield_} onChange={(e) => setYield(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
            <p className="text-xs text-[var(--color-text-secondary)] mt-1">Polska: 950-1100 kWh/kWp</p>
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Autokonsumpcja [%]</label>
            <input type="number" min="0" max="100" value={selfConsumption} onChange={(e) => setSelfConsumption(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Koszt instalacji [PLN]</label>
            <input type="number" value={investmentCost} onChange={(e) => setInvestmentCost(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Cena energii [PLN/kWh]</label>
            <input type="number" step="0.01" value={electricityPrice} onChange={(e) => setElectricityPrice(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Cena sprzedaży do sieci [PLN/kWh]</label>
            <input type="number" step="0.01" value={feedInPrice} onChange={(e) => setFeedInPrice(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
        </div>

        <div className="grid grid-cols-2 md:grid-cols-4 gap-3 mt-4">
          <div className="bg-yellow-50 dark:bg-yellow-900/20 rounded-lg p-4 text-center">
            <div className="text-xs text-[var(--color-text-secondary)]">Produkcja roczna</div>
            <div className="text-lg font-bold text-amber-600">{yearlyProduction.toFixed(0)} kWh</div>
          </div>
          <div className="bg-green-50 dark:bg-green-900/20 rounded-lg p-4 text-center">
            <div className="text-xs text-[var(--color-text-secondary)]">Autokonsumpcja</div>
            <div className="text-lg font-bold text-green-600">{selfConsumed.toFixed(0)} kWh</div>
          </div>
          <div className="bg-blue-50 dark:bg-blue-900/20 rounded-lg p-4 text-center">
            <div className="text-xs text-[var(--color-text-secondary)]">Eksport do sieci</div>
            <div className="text-lg font-bold text-blue-600">{exported.toFixed(0)} kWh</div>
          </div>
          <div className="bg-[var(--color-bg)] rounded-lg p-4 text-center">
            <div className="text-xs text-[var(--color-text-secondary)]">Oszczędność/rok</div>
            <div className="text-lg font-bold text-[var(--color-orange)]">{yearlySavings.toFixed(0)} PLN</div>
          </div>
        </div>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
          <div className="bg-[var(--color-bg)] rounded-lg p-4 text-center">
            <div className="text-sm text-[var(--color-text-secondary)]">Okres zwrotu</div>
            <div className="text-2xl font-bold text-[var(--color-orange)]">{paybackYears.toFixed(1)} lat</div>
          </div>
          <div className="bg-[var(--color-bg)] rounded-lg p-4 text-center">
            <div className="text-sm text-[var(--color-text-secondary)]">Zysk netto (25 lat)</div>
            <div className="text-2xl font-bold text-green-600">{roi25.toFixed(0)} PLN</div>
          </div>
        </div>
      </div>
    </div>
  );
}
