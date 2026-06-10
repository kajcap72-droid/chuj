"use client";

import { useState } from "react";
import { schematics, schematicCategories } from "@/data/schematics";
import { CircuitBoard, Filter, ZoomIn, ZoomOut, X } from "lucide-react";

export default function SchematicsPage() {
  const [selectedCategory, setSelectedCategory] = useState("all");
  const [expandedSchematic, setExpandedSchematic] = useState<string | null>(null);
  const [zoom, setZoom] = useState(1);

  const filtered = selectedCategory === "all" ? schematics : schematics.filter((s) => s.category === selectedCategory);
  const expanded = schematics.find((s) => s.id === expandedSchematic);

  return (
    <div className="max-w-6xl mx-auto animate-fade-in">
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-emerald-500 to-teal-600 rounded-xl flex items-center justify-center">
          <CircuitBoard size={22} className="text-white" />
        </div>
        <div>
          <h1 className="text-2xl font-bold text-[var(--color-text)]">Schematy elektryczne</h1>
          <p className="text-sm text-[var(--color-text-secondary)]">Biblioteka schematów z opisami i listą komponentów</p>
        </div>
      </div>

      <div className="flex items-center gap-2 mb-6 flex-wrap">
        <Filter size={16} className="text-[var(--color-text-secondary)]" />
        <button onClick={() => setSelectedCategory("all")} className={`px-3 py-1.5 rounded-lg text-sm transition-colors ${selectedCategory === "all" ? "bg-[var(--color-orange)] text-white" : "bg-[var(--color-card)] border border-[var(--color-border)] text-[var(--color-text-secondary)] hover:border-[var(--color-orange)]"}`}>
          Wszystkie
        </button>
        {schematicCategories.map((cat) => (
          <button key={cat} onClick={() => setSelectedCategory(cat)} className={`px-3 py-1.5 rounded-lg text-sm transition-colors ${selectedCategory === cat ? "bg-[var(--color-orange)] text-white" : "bg-[var(--color-card)] border border-[var(--color-border)] text-[var(--color-text-secondary)] hover:border-[var(--color-orange)]"}`}>
            {cat}
          </button>
        ))}
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {filtered.map((schema) => (
          <div key={schema.id} className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl overflow-hidden card-hover">
            <div
              className="p-4 cursor-pointer bg-[var(--color-bg)] flex items-center justify-center min-h-[200px]"
              onClick={() => { setExpandedSchematic(schema.id); setZoom(1); }}
            >
              <div className="w-full" dangerouslySetInnerHTML={{ __html: schema.svgContent }} />
            </div>
            <div className="p-4">
              <span className="text-xs px-2 py-0.5 rounded-full bg-[var(--color-orange)]/10 text-[var(--color-orange)]">{schema.category}</span>
              <h3 className="font-semibold text-[var(--color-text)] mt-2">{schema.title}</h3>
              <p className="text-sm text-[var(--color-text-secondary)] mt-1">{schema.description}</p>
              <div className="mt-3">
                <div className="text-xs font-medium text-[var(--color-text-secondary)] mb-1">Komponenty:</div>
                <div className="flex flex-wrap gap-1">
                  {schema.components.map((comp) => (
                    <span key={comp} className="text-xs bg-[var(--color-bg)] px-2 py-0.5 rounded text-[var(--color-text-secondary)]">{comp}</span>
                  ))}
                </div>
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* Fullscreen modal */}
      {expanded && (
        <div className="fixed inset-0 bg-black/80 z-50 flex items-center justify-center p-4" onClick={() => setExpandedSchematic(null)}>
          <div className="bg-[var(--color-card)] rounded-xl max-w-4xl w-full max-h-[90vh] overflow-auto" onClick={(e) => e.stopPropagation()}>
            <div className="flex items-center justify-between p-4 border-b border-[var(--color-border)]">
              <h3 className="font-semibold text-[var(--color-text)]">{expanded.title}</h3>
              <div className="flex items-center gap-2">
                <button onClick={() => setZoom((z) => Math.max(0.5, z - 0.25))} className="p-1.5 rounded hover:bg-[var(--color-bg)]"><ZoomOut size={18} /></button>
                <span className="text-sm text-[var(--color-text-secondary)]">{(zoom * 100).toFixed(0)}%</span>
                <button onClick={() => setZoom((z) => Math.min(3, z + 0.25))} className="p-1.5 rounded hover:bg-[var(--color-bg)]"><ZoomIn size={18} /></button>
                <button onClick={() => setExpandedSchematic(null)} className="p-1.5 rounded hover:bg-[var(--color-bg)]"><X size={18} /></button>
              </div>
            </div>
            <div className="p-6 overflow-auto flex items-center justify-center" style={{ transform: `scale(${zoom})`, transformOrigin: "center top" }}>
              <div className="w-full max-w-2xl" dangerouslySetInnerHTML={{ __html: expanded.svgContent }} />
            </div>
            <div className="p-4 border-t border-[var(--color-border)]">
              <p className="text-sm text-[var(--color-text-secondary)]">{expanded.description}</p>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
