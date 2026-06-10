"use client";

import { useState } from "react";
import { Zap, ArrowLeft, CheckCircle, AlertTriangle, XCircle } from "lucide-react";
import Link from "next/link";

const resistivity = { Cu: 0.0175, Al: 0.028 };

export default function VoltageDropCalculator() {
  const [length, setLength] = useState("30");
  const [crossSection, setCrossSection] = useState("2.5");
  const [material, setMaterial] = useState<"Cu" | "Al">("Cu");
  const [voltage, setVoltage] = useState("230");
  const [power, setPower] = useState("3000");
  const [cosfi, setCosfi] = useState("1");
  const [phases, setPhases] = useState<"1" | "3">("1");

  const calculate = () => {
    const L = parseFloat(length);
    const S = parseFloat(crossSection);
    const U = parseFloat(voltage);
    const P = parseFloat(power);
    const cf = parseFloat(cosfi);
    const rho = resistivity[material];

    if (isNaN(L) || isNaN(S) || isNaN(U) || isNaN(P) || isNaN(cf) || S === 0 || U === 0) {
      return null;
    }

    const I = phases === "1" ? P / (U * cf) : P / (Math.sqrt(3) * U * cf);
    const R = (rho * L * 2) / S;
    const k = phases === "1" ? 2 : Math.sqrt(3);
    const drop = k * I * (rho * L / S);
    const dropPercent = (drop / U) * 100;

    return { current: I, resistance: R, drop, dropPercent };
  };

  const result = calculate();

  const getStatus = (percent: number) => {
    if (percent <= 3) return { color: "text-green-600", bg: "bg-green-50 dark:bg-green-900/20", icon: CheckCircle, label: "Zgodny z normą (oświetlenie ≤3%)" };
    if (percent <= 5) return { color: "text-amber-600", bg: "bg-amber-50 dark:bg-amber-900/20", icon: AlertTriangle, label: "Dopuszczalny (instalacje pozostałe ≤5%)" };
    return { color: "text-red-600", bg: "bg-red-50 dark:bg-red-900/20", icon: XCircle, label: "Przekroczony dopuszczalny spadek napięcia" };
  };

  return (
    <div className="max-w-3xl mx-auto animate-fade-in">
      <Link href="/kalkulatory" className="inline-flex items-center gap-1 text-sm text-[var(--color-text-secondary)] hover:text-[var(--color-orange)] mb-4">
        <ArrowLeft size={16} /> Kalkulatory
      </Link>
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-orange-500 to-red-500 rounded-xl flex items-center justify-center">
          <Zap size={22} className="text-white" />
        </div>
        <h1 className="text-2xl font-bold text-[var(--color-text)]">Kalkulator spadku napięcia</h1>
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
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">Materiał przewodu</label>
            <select value={material} onChange={(e) => setMaterial(e.target.value as "Cu" | "Al")} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm">
              <option value="Cu">Miedź (Cu) – ρ=0.0175 Ω·mm²/m</option>
              <option value="Al">Aluminium (Al) – ρ=0.028 Ω·mm²/m</option>
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">Długość przewodu [m]</label>
            <input type="number" value={length} onChange={(e) => setLength(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">Przekrój przewodu [mm²]</label>
            <select value={crossSection} onChange={(e) => setCrossSection(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm">
              {["1.5", "2.5", "4", "6", "10", "16", "25", "35", "50", "70", "95", "120", "150", "185", "240"].map((s) => (
                <option key={s} value={s}>{s} mm²</option>
              ))}
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">Napięcie [V]</label>
            <input type="number" value={voltage} onChange={(e) => setVoltage(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">Moc [W]</label>
            <input type="number" value={power} onChange={(e) => setPower(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">Współczynnik mocy (cosφ)</label>
            <input type="number" step="0.01" min="0.1" max="1" value={cosfi} onChange={(e) => setCosfi(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
        </div>

        {result && (
          <div className="mt-6 space-y-3">
            <h3 className="font-semibold text-[var(--color-text)] text-lg">Wyniki:</h3>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
              <div className="bg-[var(--color-bg)] rounded-lg p-4">
                <div className="text-sm text-[var(--color-text-secondary)]">Prąd obciążenia</div>
                <div className="text-xl font-bold text-[var(--color-text)]">{result.current.toFixed(2)} A</div>
              </div>
              <div className="bg-[var(--color-bg)] rounded-lg p-4">
                <div className="text-sm text-[var(--color-text-secondary)]">Rezystancja przewodu</div>
                <div className="text-xl font-bold text-[var(--color-text)]">{result.resistance.toFixed(4)} Ω</div>
              </div>
              <div className="bg-[var(--color-bg)] rounded-lg p-4">
                <div className="text-sm text-[var(--color-text-secondary)]">Spadek napięcia</div>
                <div className="text-xl font-bold text-[var(--color-orange)]">{result.drop.toFixed(2)} V</div>
              </div>
              <div className="bg-[var(--color-bg)] rounded-lg p-4">
                <div className="text-sm text-[var(--color-text-secondary)]">Spadek procentowy</div>
                <div className="text-xl font-bold text-[var(--color-orange)]">{result.dropPercent.toFixed(2)}%</div>
              </div>
            </div>

            {(() => {
              const status = getStatus(result.dropPercent);
              const StatusIcon = status.icon;
              return (
                <div className={`${status.bg} rounded-lg p-4 flex items-center gap-3`}>
                  <StatusIcon size={24} className={status.color} />
                  <div>
                    <div className={`font-medium ${status.color}`}>{status.label}</div>
                    <div className="text-xs text-[var(--color-text-secondary)] mt-0.5">
                      Wg PN-HD 60364: oświetlenie max 3%, pozostałe max 5%
                    </div>
                  </div>
                </div>
              );
            })()}
          </div>
        )}
      </div>
    </div>
  );
}
