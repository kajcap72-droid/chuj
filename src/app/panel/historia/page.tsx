"use client";

import { History, ArrowLeft, Calculator, Trash2 } from "lucide-react";
import Link from "next/link";

const demoHistory = [
  { id: "1", type: "Spadek napięcia", date: "2024-01-15 14:30", params: "30m, 2.5mm² Cu, 3000W, 230V", result: "Spadek: 3.04V (1.32%)" },
  { id: "2", type: "Moc", date: "2024-01-15 14:25", params: "230V, 16A, cosφ=0.85, 1-faz", result: "P=3128W, Q=1939var, S=3680VA" },
  { id: "3", type: "Dobór zabezpieczeń", date: "2024-01-14 10:00", params: "5500W, 230V, 1-faz, cosφ=1", result: "B25A, RCD typ A 30mA, 4mm² Cu" },
  { id: "4", type: "Fotowoltaika", date: "2024-01-13 09:15", params: "10kWp, 1050 kWh/kWp, 30%", result: "Produkcja: 10500 kWh/rok, zwrot: 5.8 lat" },
];

export default function HistoryPage() {
  return (
    <div className="max-w-4xl mx-auto animate-fade-in">
      <Link href="/panel" className="inline-flex items-center gap-1 text-sm text-[var(--color-text-secondary)] hover:text-[var(--color-orange)] mb-4">
        <ArrowLeft size={16} /> Panel
      </Link>
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-blue-500 to-indigo-600 rounded-xl flex items-center justify-center">
          <History size={22} className="text-white" />
        </div>
        <h1 className="text-2xl font-bold text-[var(--color-text)]">Historia obliczeń</h1>
      </div>

      <div className="bg-amber-50 dark:bg-amber-900/20 border border-amber-200 dark:border-amber-800 rounded-lg p-3 mb-4 text-sm text-amber-700 dark:text-amber-400">
        Demo — po zalogowaniu historia będzie synchronizowana z kontem.
      </div>

      <div className="space-y-2">
        {demoHistory.map((item) => (
          <div key={item.id} className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-lg p-4 flex items-center gap-4">
            <div className="w-10 h-10 bg-[var(--color-bg)] rounded-lg flex items-center justify-center flex-shrink-0">
              <Calculator size={18} className="text-[var(--color-orange)]" />
            </div>
            <div className="flex-1 min-w-0">
              <div className="flex items-center gap-2">
                <span className="font-medium text-[var(--color-text)] text-sm">{item.type}</span>
                <span className="text-xs text-[var(--color-text-secondary)]">{item.date}</span>
              </div>
              <p className="text-xs text-[var(--color-text-secondary)] mt-0.5">{item.params}</p>
              <p className="text-sm font-medium text-[var(--color-orange)] mt-1">{item.result}</p>
            </div>
            <button className="p-2 text-[var(--color-text-secondary)] hover:text-red-500 rounded-lg hover:bg-red-50 dark:hover:bg-red-900/20">
              <Trash2 size={16} />
            </button>
          </div>
        ))}
      </div>
    </div>
  );
}
