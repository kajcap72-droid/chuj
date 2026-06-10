import Link from "next/link";
import {
  BookOpen,
  Calculator,
  CircuitBoard,
  Cable,
  Shield,
  Bot,
  Wrench,
  User,
  Zap,
  ArrowRight,
} from "lucide-react";

const modules = [
  {
    href: "/baza-wiedzy",
    icon: BookOpen,
    title: "Baza wiedzy i norm",
    description: "Normy PN-HD 60364, PN-EN 61439, PN-EN 62305, przepisy SEP. Kompletna baza wiedzy elektryka.",
    color: "from-blue-600 to-indigo-700",
  },
  {
    href: "/kalkulatory",
    icon: Calculator,
    title: "Kalkulatory techniczne",
    description: "Spadek napięcia, obciążalność przewodów, moc, dobór zabezpieczeń, fotowoltaika i więcej.",
    color: "from-orange-500 to-red-600",
  },
  {
    href: "/schematy",
    icon: CircuitBoard,
    title: "Schematy elektryczne",
    description: "Biblioteka schematów: instalacje domowe, rozdzielnice, silniki, automatyka, fotowoltaika.",
    color: "from-emerald-500 to-teal-600",
  },
  {
    href: "/przewody",
    icon: Cable,
    title: "Baza przewodów i kabli",
    description: "Katalog: YDY, YDYp, YKY, NAYY, LgY i inne. Parametry, obciążalność, zastosowania.",
    color: "from-purple-500 to-violet-600",
  },
  {
    href: "/zabezpieczenia",
    icon: Shield,
    title: "Baza zabezpieczeń",
    description: "Wyłączniki nadprądowe B/C/D/K, RCD AC/A/F/B, RCBO, ograniczniki SPD Typ 1/2/3.",
    color: "from-red-500 to-rose-600",
  },
  {
    href: "/asystent",
    icon: Bot,
    title: "Asystent AI",
    description: "Chatbot AI odpowiada na pytania techniczne z zakresu elektryki, norm i instalacji.",
    color: "from-cyan-500 to-blue-600",
  },
  {
    href: "/narzedzia",
    icon: Wrench,
    title: "Narzędzia terenowe",
    description: "Dziennik pomiarów, tabele IP/IK, czujniki NTC/Pt100, stacje ładowania EV, protokoły PDF.",
    color: "from-amber-500 to-orange-600",
  },
  {
    href: "/panel",
    icon: User,
    title: "Panel użytkownika",
    description: "Rejestracja, logowanie, historia obliczeń, ulubione schematy, eksport danych.",
    color: "from-slate-500 to-gray-600",
  },
];

export default function HomePage() {
  return (
    <div className="max-w-7xl mx-auto animate-fade-in">
      {/* Hero Section */}
      <div className="relative overflow-hidden rounded-2xl bg-gradient-to-br from-[var(--color-navy-dark)] to-[var(--color-navy)] p-8 md:p-12 mb-8 text-white">
        <div className="absolute top-0 right-0 w-64 h-64 bg-[var(--color-orange)] rounded-full opacity-10 -translate-y-1/2 translate-x-1/2" />
        <div className="absolute bottom-0 left-0 w-48 h-48 bg-[var(--color-orange)] rounded-full opacity-5 translate-y-1/2 -translate-x-1/2" />
        <div className="relative z-10">
          <div className="flex items-center gap-3 mb-4">
            <div className="w-12 h-12 bg-[var(--color-orange)] rounded-xl flex items-center justify-center shadow-lg">
              <Zap size={28} />
            </div>
            <div>
              <h1 className="text-2xl md:text-4xl font-bold">Elektryk Wysokich Napięć</h1>
              <p className="text-orange-300 text-sm md:text-base">Kompletne centrum wiedzy technicznej</p>
            </div>
          </div>
          <p className="text-white/80 max-w-2xl text-sm md:text-base leading-relaxed mt-4">
            Profesjonalna aplikacja dla elektryków, instalatorów, projektantów i uczniów szkół elektrycznych.
            Kalkulatory, schematy, normy, baza przewodów i zabezpieczeń — wszystko w jednym miejscu.
          </p>
        </div>
      </div>

      {/* Modules Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4 md:gap-6">
        {modules.map((module) => {
          const Icon = module.icon;
          return (
            <Link
              key={module.href}
              href={module.href}
              className="group bg-[var(--color-card)] rounded-xl border border-[var(--color-border)] p-5 card-hover block"
            >
              <div className={`w-12 h-12 rounded-xl bg-gradient-to-br ${module.color} flex items-center justify-center mb-4 shadow-md group-hover:scale-110 transition-transform`}>
                <Icon size={24} className="text-white" />
              </div>
              <h2 className="font-semibold text-[var(--color-text)] mb-2 group-hover:text-[var(--color-orange)] transition-colors">
                {module.title}
              </h2>
              <p className="text-sm text-[var(--color-text-secondary)] leading-relaxed mb-3">
                {module.description}
              </p>
              <div className="flex items-center gap-1 text-xs font-medium text-[var(--color-orange)] opacity-0 group-hover:opacity-100 transition-opacity">
                Otwórz <ArrowRight size={14} />
              </div>
            </Link>
          );
        })}
      </div>

      {/* Quick Stats */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mt-8">
        {[
          { label: "Artykułów w bazie", value: "12+", icon: BookOpen },
          { label: "Kalkulatorów", value: "8", icon: Calculator },
          { label: "Schematów", value: "8+", icon: CircuitBoard },
          { label: "Przewodów w bazie", value: "10+", icon: Cable },
        ].map((stat) => {
          const Icon = stat.icon;
          return (
            <div key={stat.label} className="bg-[var(--color-card)] rounded-xl border border-[var(--color-border)] p-4 text-center">
              <Icon size={20} className="mx-auto mb-2 text-[var(--color-orange)]" />
              <div className="text-2xl font-bold text-[var(--color-text)]">{stat.value}</div>
              <div className="text-xs text-[var(--color-text-secondary)]">{stat.label}</div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
