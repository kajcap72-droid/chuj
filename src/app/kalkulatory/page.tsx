import Link from "next/link";
import { Calculator, Zap, Cable, Gauge, Shield, Omega, BatteryCharging, Coins, Sun } from "lucide-react";

const calculators = [
  { href: "/kalkulatory/spadek-napiecia", icon: Zap, title: "Spadek napięcia", description: "Oblicz spadek napięcia na przewodzie dla zadanej mocy, długości i przekroju.", color: "from-orange-500 to-red-500" },
  { href: "/kalkulatory/obciazalnosc", icon: Cable, title: "Obciążalność przewodów", description: "Wyznacz dopuszczalny prąd obciążenia przewodu z uwzględnieniem warunków montażu.", color: "from-blue-500 to-indigo-600" },
  { href: "/kalkulatory/moc", icon: Gauge, title: "Kalkulator mocy", description: "Oblicz moc czynną, bierną i pozorną dla obwodów jedno- i trójfazowych.", color: "from-emerald-500 to-teal-600" },
  { href: "/kalkulatory/zabezpieczenia", icon: Shield, title: "Dobór zabezpieczeń", description: "Dobierz wyłącznik nadprądowy, RCD i przekrój przewodu na podstawie mocy odbiornika.", color: "from-red-500 to-rose-600" },
  { href: "/kalkulatory/rezystancja", icon: Omega, title: "Rezystancja przewodu", description: "Oblicz rezystancję przewodu na podstawie długości, przekroju i materiału.", color: "from-purple-500 to-violet-600" },
  { href: "/kalkulatory/energia", icon: BatteryCharging, title: "Energia elektryczna", description: "Oblicz zużycie energii elektrycznej na podstawie mocy i czasu pracy urządzenia.", color: "from-cyan-500 to-blue-600" },
  { href: "/kalkulatory/koszty", icon: Coins, title: "Koszty energii", description: "Oblicz miesięczne i roczne koszty zużycia energii elektrycznej.", color: "from-amber-500 to-orange-600" },
  { href: "/kalkulatory/fotowoltaika", icon: Sun, title: "Kalkulator fotowoltaiczny", description: "Produkcja energii, autokonsumpcja, okres zwrotu inwestycji PV.", color: "from-yellow-500 to-amber-600" },
];

export default function CalculatorsPage() {
  return (
    <div className="max-w-5xl mx-auto animate-fade-in">
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-orange-500 to-red-600 rounded-xl flex items-center justify-center">
          <Calculator size={22} className="text-white" />
        </div>
        <div>
          <h1 className="text-2xl font-bold text-[var(--color-text)]">Kalkulatory techniczne</h1>
          <p className="text-sm text-[var(--color-text-secondary)]">Profesjonalne narzędzia obliczeniowe dla elektryków</p>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {calculators.map((calc) => {
          const Icon = calc.icon;
          return (
            <Link
              key={calc.href}
              href={calc.href}
              className="group bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl p-5 card-hover flex items-start gap-4"
            >
              <div className={`w-12 h-12 rounded-xl bg-gradient-to-br ${calc.color} flex items-center justify-center flex-shrink-0 group-hover:scale-110 transition-transform`}>
                <Icon size={24} className="text-white" />
              </div>
              <div>
                <h2 className="font-semibold text-[var(--color-text)] group-hover:text-[var(--color-orange)] transition-colors">{calc.title}</h2>
                <p className="text-sm text-[var(--color-text-secondary)] mt-1">{calc.description}</p>
              </div>
            </Link>
          );
        })}
      </div>
    </div>
  );
}
