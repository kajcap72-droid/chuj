"use client";

import { useState } from "react";
import { ClipboardList, Plus, Trash2, Download, ArrowLeft } from "lucide-react";
import Link from "next/link";

interface MeasurementEntry {
  id: string;
  date: string;
  type: string;
  value: string;
  unit: string;
  location: string;
  notes: string;
}

const measurementTypes = [
  { type: "Rezystancja izolacji", unit: "MΩ" },
  { type: "Impedancja pętli zwarcia", unit: "Ω" },
  { type: "Czas wyzwolenia RCD", unit: "ms" },
  { type: "Prąd wyzwolenia RCD", unit: "mA" },
  { type: "Rezystancja uziemienia", unit: "Ω" },
  { type: "Ciągłość PE", unit: "Ω" },
  { type: "Napięcie", unit: "V" },
  { type: "Prąd", unit: "A" },
];

export default function MeasurementLogPage() {
  const [entries, setEntries] = useState<MeasurementEntry[]>([]);
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ type: "Rezystancja izolacji", value: "", location: "", notes: "" });

  const addEntry = () => {
    const mt = measurementTypes.find((m) => m.type === form.type);
    setEntries([
      ...entries,
      {
        id: Date.now().toString(),
        date: new Date().toLocaleString("pl-PL"),
        type: form.type,
        value: form.value,
        unit: mt?.unit || "",
        location: form.location,
        notes: form.notes,
      },
    ]);
    setForm({ type: "Rezystancja izolacji", value: "", location: "", notes: "" });
    setShowForm(false);
  };

  const removeEntry = (id: string) => setEntries(entries.filter((e) => e.id !== id));

  return (
    <div className="max-w-4xl mx-auto animate-fade-in">
      <Link href="/narzedzia" className="inline-flex items-center gap-1 text-sm text-[var(--color-text-secondary)] hover:text-[var(--color-orange)] mb-4">
        <ArrowLeft size={16} /> Narzędzia
      </Link>
      <div className="flex items-center justify-between mb-6">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 bg-gradient-to-br from-blue-500 to-indigo-600 rounded-xl flex items-center justify-center">
            <ClipboardList size={22} className="text-white" />
          </div>
          <h1 className="text-2xl font-bold text-[var(--color-text)]">Dziennik pomiarów</h1>
        </div>
        <button onClick={() => setShowForm(true)} className="flex items-center gap-2 px-4 py-2 bg-[var(--color-orange)] text-white rounded-lg text-sm hover:opacity-90 transition-opacity">
          <Plus size={16} /> Dodaj pomiar
        </button>
      </div>

      {showForm && (
        <div className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl p-4 mb-4 animate-fade-in">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            <div>
              <label className="block text-sm font-medium mb-1">Typ pomiaru</label>
              <select value={form.type} onChange={(e) => setForm({ ...form, type: e.target.value })} className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm">
                {measurementTypes.map((m) => <option key={m.type} value={m.type}>{m.type} [{m.unit}]</option>)}
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium mb-1">Wartość</label>
              <input type="text" value={form.value} onChange={(e) => setForm({ ...form, value: e.target.value })} placeholder="np. 150" className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
            </div>
            <div>
              <label className="block text-sm font-medium mb-1">Lokalizacja</label>
              <input type="text" value={form.location} onChange={(e) => setForm({ ...form, location: e.target.value })} placeholder="np. Mieszkanie 5, obwód 3" className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
            </div>
            <div>
              <label className="block text-sm font-medium mb-1">Notatki</label>
              <input type="text" value={form.notes} onChange={(e) => setForm({ ...form, notes: e.target.value })} placeholder="Dodatkowe uwagi" className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
            </div>
          </div>
          <div className="flex gap-2 mt-3">
            <button onClick={addEntry} className="px-4 py-2 bg-[var(--color-orange)] text-white rounded-lg text-sm">Zapisz</button>
            <button onClick={() => setShowForm(false)} className="px-4 py-2 bg-[var(--color-bg)] border border-[var(--color-border)] rounded-lg text-sm">Anuluj</button>
          </div>
        </div>
      )}

      {entries.length === 0 ? (
        <div className="text-center py-12 text-[var(--color-text-secondary)]">
          <ClipboardList size={48} className="mx-auto mb-4 opacity-30" />
          <p>Brak zapisanych pomiarów. Kliknij &quot;Dodaj pomiar&quot; aby rozpocząć.</p>
        </div>
      ) : (
        <div className="space-y-2">
          {entries.map((entry) => (
            <div key={entry.id} className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-lg p-3 flex items-center gap-4">
              <div className="flex-1 grid grid-cols-2 md:grid-cols-5 gap-2 text-sm">
                <div><span className="text-xs text-[var(--color-text-secondary)]">Data:</span><br />{entry.date}</div>
                <div><span className="text-xs text-[var(--color-text-secondary)]">Typ:</span><br />{entry.type}</div>
                <div><span className="text-xs text-[var(--color-text-secondary)]">Wartość:</span><br /><strong>{entry.value} {entry.unit}</strong></div>
                <div><span className="text-xs text-[var(--color-text-secondary)]">Lokalizacja:</span><br />{entry.location}</div>
                <div><span className="text-xs text-[var(--color-text-secondary)]">Notatki:</span><br />{entry.notes}</div>
              </div>
              <button onClick={() => removeEntry(entry.id)} className="p-2 text-red-500 hover:bg-red-50 dark:hover:bg-red-900/20 rounded-lg">
                <Trash2 size={16} />
              </button>
            </div>
          ))}
          <button className="flex items-center gap-2 px-4 py-2 bg-[var(--color-bg)] border border-[var(--color-border)] rounded-lg text-sm hover:border-[var(--color-orange)] transition-colors mt-4">
            <Download size={16} /> Eksportuj do PDF
          </button>
        </div>
      )}
    </div>
  );
}
