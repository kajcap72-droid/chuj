"use client";

import { evChargingModes } from "@/data/field-tools";
import { Car, ArrowLeft, Zap } from "lucide-react";
import Link from "next/link";
import { useState } from "react";

export default function EVChargingPage() {
  const [chargerPower, setChargerPower] = useState("11");
  const [batteryCapacity, setBatteryCapacity] = useState("60");
  const [currentSoc, setCurrentSoc] = useState("20");
  const [targetSoc, setTargetSoc] = useState("80");

  const cp = parseFloat(chargerPower);
  const bc = parseFloat(batteryCapacity);
  const cs = parseFloat(currentSoc) / 100;
  const ts = parseFloat(targetSoc) / 100;
  const energyNeeded = bc * (ts - cs);
  const chargingTime = energyNeeded / (cp * 0.92);

  return (
    <div className="max-w-5xl mx-auto animate-fade-in">
      <Link href="/narzedzia" className="inline-flex items-center gap-1 text-sm text-[var(--color-text-secondary)] hover:text-[var(--color-orange)] mb-4">
        <ArrowLeft size={16} /> Narzędzia
      </Link>
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-amber-500 to-orange-600 rounded-xl flex items-center justify-center">
          <Car size={22} className="text-white" />
        </div>
        <h1 className="text-2xl font-bold text-[var(--color-text)]">Stacje ładowania EV</h1>
      </div>

      {/* Charging time calculator */}
      <div className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl p-6 mb-6">
        <h2 className="font-semibold text-[var(--color-text)] mb-4 flex items-center gap-2"><Zap size={18} className="text-[var(--color-orange)]" /> Kalkulator czasu ładowania</h2>
        <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
          <div>
            <label className="block text-sm font-medium mb-1">Moc ładowarki [kW]</label>
            <input type="number" value={chargerPower} onChange={(e) => setChargerPower(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Pojemność baterii [kWh]</label>
            <input type="number" value={batteryCapacity} onChange={(e) => setBatteryCapacity(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Aktualny SoC [%]</label>
            <input type="number" value={currentSoc} onChange={(e) => setCurrentSoc(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Docelowy SoC [%]</label>
            <input type="number" value={targetSoc} onChange={(e) => setTargetSoc(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
        </div>
        {!isNaN(chargingTime) && chargingTime > 0 && (
          <div className="mt-4 grid grid-cols-1 md:grid-cols-3 gap-3">
            <div className="bg-[var(--color-bg)] rounded-lg p-3 text-center">
              <div className="text-xs text-[var(--color-text-secondary)]">Energia do naładowania</div>
              <div className="text-lg font-bold text-[var(--color-text)]">{energyNeeded.toFixed(1)} kWh</div>
            </div>
            <div className="bg-amber-50 dark:bg-amber-900/20 rounded-lg p-3 text-center">
              <div className="text-xs text-[var(--color-text-secondary)]">Czas ładowania</div>
              <div className="text-lg font-bold text-[var(--color-orange)]">{Math.floor(chargingTime)}h {Math.round((chargingTime % 1) * 60)}min</div>
            </div>
            <div className="bg-[var(--color-bg)] rounded-lg p-3 text-center">
              <div className="text-xs text-[var(--color-text-secondary)]">Sprawność (założona)</div>
              <div className="text-lg font-bold text-[var(--color-text)]">92%</div>
            </div>
          </div>
        )}
      </div>

      {/* Charging modes */}
      <h2 className="text-lg font-semibold text-[var(--color-text)] mb-4">Tryby ładowania (IEC 61851)</h2>
      <div className="space-y-3">
        {evChargingModes.map((mode) => (
          <div key={mode.mode} className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl p-4">
            <div className="flex items-center gap-3 mb-3">
              <div className="w-12 h-12 bg-gradient-to-br from-amber-500 to-orange-600 rounded-xl flex items-center justify-center">
                <span className="text-white font-bold text-xs">{mode.mode.replace("Mode ", "M")}</span>
              </div>
              <div>
                <h3 className="font-semibold text-[var(--color-text)]">{mode.mode}</h3>
                <p className="text-sm text-[var(--color-text-secondary)]">{mode.description}</p>
              </div>
            </div>
            <div className="grid grid-cols-2 md:grid-cols-3 gap-2 text-sm">
              {[
                { label: "Moc", value: mode.power },
                { label: "Prąd", value: mode.current },
                { label: "Napięcie", value: mode.voltage },
                { label: "Złącze", value: mode.connector },
                { label: "Komunikacja", value: mode.communication },
                { label: "Zabezpieczenia", value: mode.protection },
              ].map((field) => (
                <div key={field.label} className="bg-[var(--color-bg)] rounded-lg p-2">
                  <div className="text-xs text-[var(--color-text-secondary)]">{field.label}</div>
                  <div className="font-medium text-[var(--color-text)]">{field.value}</div>
                </div>
              ))}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
