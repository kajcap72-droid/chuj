"use client";

import { Star, ArrowLeft, CircuitBoard } from "lucide-react";
import Link from "next/link";

const demoFavorites = [
  { id: "1", title: "Oświetlenie – łącznik pojedynczy", category: "Instalacje domowe" },
  { id: "2", title: "Rozdzielnica trójfazowa", category: "Rozdzielnice" },
  { id: "3", title: "Rozruch gwiazda-trójkąt", category: "Silniki" },
];

export default function FavoritesPage() {
  return (
    <div className="max-w-4xl mx-auto animate-fade-in">
      <Link href="/panel" className="inline-flex items-center gap-1 text-sm text-[var(--color-text-secondary)] hover:text-[var(--color-orange)] mb-4">
        <ArrowLeft size={16} /> Panel
      </Link>
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-amber-500 to-orange-600 rounded-xl flex items-center justify-center">
          <Star size={22} className="text-white" />
        </div>
        <h1 className="text-2xl font-bold text-[var(--color-text)]">Ulubione schematy</h1>
      </div>

      <div className="bg-amber-50 dark:bg-amber-900/20 border border-amber-200 dark:border-amber-800 rounded-lg p-3 mb-4 text-sm text-amber-700 dark:text-amber-400">
        Demo — ulubione zostaną zsynchronizowane po zalogowaniu.
      </div>

      <div className="space-y-2">
        {demoFavorites.map((item) => (
          <div key={item.id} className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-lg p-4 flex items-center gap-4">
            <div className="w-10 h-10 bg-[var(--color-bg)] rounded-lg flex items-center justify-center flex-shrink-0">
              <CircuitBoard size={18} className="text-[var(--color-orange)]" />
            </div>
            <div className="flex-1">
              <div className="font-medium text-[var(--color-text)] text-sm">{item.title}</div>
              <span className="text-xs text-[var(--color-text-secondary)]">{item.category}</span>
            </div>
            <Link href="/schematy" className="text-sm text-[var(--color-orange)] hover:underline">
              Otwórz
            </Link>
          </div>
        ))}
      </div>
    </div>
  );
}
