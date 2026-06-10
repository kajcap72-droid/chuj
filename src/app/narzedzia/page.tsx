import Link from "next/link";
import { Wrench, ClipboardList, Shield, Thermometer, Car } from "lucide-react";

const tools = [
  { href: "/narzedzia/dziennik", icon: ClipboardList, title: "Dziennik pomiarów", description: "Zapisuj pomiary: rezystancja izolacji, impedancja pętli, RCD, uziemienie. Generuj protokoły.", color: "from-blue-500 to-indigo-600" },
  { href: "/narzedzia/normy-ip", icon: Shield, title: "Normy IP / IK", description: "Pełna tabela IP00–IP69K, klasy IK. Dobór stopnia ochrony do strefy.", color: "from-emerald-500 to-teal-600" },
  { href: "/narzedzia/czujniki", icon: Thermometer, title: "Tabele czujników", description: "NTC/PTC, Pt100/Pt1000, termopary K/J/T/E. Tabele rezystancji vs temperatura.", color: "from-purple-500 to-violet-600" },
  { href: "/narzedzia/stacje-ev", icon: Car, title: "Stacje ładowania EV", description: "Tryby Mode 1-4, dobór zabezpieczeń, kalkulator czasu ładowania, norma IEC 61851.", color: "from-amber-500 to-orange-600" },
];

export default function FieldToolsPage() {
  return (
    <div className="max-w-5xl mx-auto animate-fade-in">
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-amber-500 to-orange-600 rounded-xl flex items-center justify-center">
          <Wrench size={22} className="text-white" />
        </div>
        <div>
          <h1 className="text-2xl font-bold text-[var(--color-text)]">Narzędzia terenowe</h1>
          <p className="text-sm text-[var(--color-text-secondary)]">Dziennik pomiarów, tabele IP, czujniki, stacje EV</p>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {tools.map((tool) => {
          const Icon = tool.icon;
          return (
            <Link key={tool.href} href={tool.href} className="group bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl p-5 card-hover flex items-start gap-4">
              <div className={`w-12 h-12 rounded-xl bg-gradient-to-br ${tool.color} flex items-center justify-center flex-shrink-0 group-hover:scale-110 transition-transform`}>
                <Icon size={24} className="text-white" />
              </div>
              <div>
                <h2 className="font-semibold text-[var(--color-text)] group-hover:text-[var(--color-orange)] transition-colors">{tool.title}</h2>
                <p className="text-sm text-[var(--color-text-secondary)] mt-1">{tool.description}</p>
              </div>
            </Link>
          );
        })}
      </div>
    </div>
  );
}
