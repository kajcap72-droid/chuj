"use client";

import { useState } from "react";
import { Shield, ArrowLeft, CheckCircle } from "lucide-react";
import Link from "next/link";

export default function ProtectionCalculator() {
  const [power, setPower] = useState("3000");
  const [voltage, setVoltage] = useState("230");
  const [phases, setPhases] = useState<"1" | "3">("1");
  const [cosfi, setCosfi] = useState("1");
  const [deviceType, setDeviceType] = useState("general");

  const P = parseFloat(power);
  const U = parseFloat(voltage);
  const cf = parseFloat(cosfi);
  const I = phases === "1" ? P / (U * cf) : P / (Math.sqrt(3) * U * cf);

  const mcbRatings = [6, 10, 13, 16, 20, 25, 32, 40, 50, 63, 80, 100];
  const cableSections = [
    { section: 1.5, capacity: 17.5 }, { section: 2.5, capacity: 24 },
    { section: 4, capacity: 32 }, { section: 6, capacity: 41 },
    { section: 10, capacity: 57 }, { section: 16, capacity: 76 },
    { section: 25, capacity: 101 }, { section: 35, capacity: 125 },
  ];

  const selectedMcb = mcbRatings.find((r) => r >= I) || mcbRatings[mcbRatings.length - 1];
  const selectedCable = cableSections.find((c) => c.capacity >= selectedMcb) || cableSections[cableSections.length - 1];
  const mcbChar = deviceType === "motor" ? "C" : "B";
  const rcdType = deviceType === "ev" ? "B" : deviceType === "inverter" ? "A" : "A";
  const rcdCurrent = deviceType === "ev" || deviceType === "inverter" ? "30mA" : "30mA";

  return (
    <div className="max-w-3xl mx-auto animate-fade-in">
      <Link href="/kalkulatory" className="inline-flex items-center gap-1 text-sm text-[var(--color-text-secondary)] hover:text-[var(--color-orange)] mb-4">
        <ArrowLeft size={16} /> Kalkulatory
      </Link>
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-red-500 to-rose-600 rounded-xl flex items-center justify-center">
          <Shield size={22} className="text-white" />
        </div>
        <h1 className="text-2xl font-bold text-[var(--color-text)]">Dobór zabezpieczeń</h1>
      </div>

      <div className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl p-6 space-y-4">
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">Rodzaj odbiornika</label>
            <select value={deviceType} onChange={(e) => setDeviceType(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm">
              <option value="general">Ogólne (oświetlenie, gniazda)</option>
              <option value="motor">Silnik elektryczny</option>
              <option value="inverter">Urządzenie z falownikiem</option>
              <option value="ev">Stacja ładowania EV</option>
              <option value="heating">Grzejnik / ogrzewanie</option>
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">Układ fazowy</label>
            <select value={phases} onChange={(e) => { setPhases(e.target.value as "1" | "3"); setVoltage(e.target.value === "3" ? "400" : "230"); }} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm">
              <option value="1">Jednofazowy</option>
              <option value="3">Trójfazowy</option>
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">Moc [W]</label>
            <input type="number" value={power} onChange={(e) => setPower(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
          <div>
            <label className="block text-sm font-medium text-[var(--color-text)] mb-1">cosφ</label>
            <input type="number" step="0.01" value={cosfi} onChange={(e) => setCosfi(e.target.value)} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
          </div>
        </div>

        {!isNaN(I) && I > 0 && (
          <div className="mt-6 space-y-3">
            <h3 className="font-semibold text-[var(--color-text)] text-lg">Dobrane zabezpieczenia:</h3>
            <div className="bg-[var(--color-bg)] rounded-lg p-4">
              <div className="text-sm text-[var(--color-text-secondary)]">Prąd obliczeniowy</div>
              <div className="text-xl font-bold text-[var(--color-text)]">{I.toFixed(2)} A</div>
            </div>
            <div className="space-y-2">
              {[
                { label: "Wyłącznik nadprądowy", value: `${mcbChar}${selectedMcb}A ${phases === "3" ? "3P" : "1P"}` },
                { label: "Wyłącznik różnicowoprądowy", value: `RCD typ ${rcdType}, IΔn=${rcdCurrent}, ${selectedMcb >= 32 ? "63" : "40"}A` },
                { label: "Minimalny przekrój przewodu", value: `${selectedCable.section} mm² Cu (obciążalność ${selectedCable.capacity}A)` },
                { label: "Warunek koordynacji", value: `I_b(${I.toFixed(1)}A) ≤ I_n(${selectedMcb}A) ≤ I_z(${selectedCable.capacity}A)` },
              ].map((item) => (
                <div key={item.label} className="flex items-center gap-3 bg-[var(--color-bg)] rounded-lg p-3">
                  <CheckCircle size={18} className="text-green-600 flex-shrink-0" />
                  <div>
                    <div className="text-xs text-[var(--color-text-secondary)]">{item.label}</div>
                    <div className="font-medium text-[var(--color-text)] text-sm">{item.value}</div>
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
