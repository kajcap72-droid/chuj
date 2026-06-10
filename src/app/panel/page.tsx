import Link from "next/link";
import { User, LogIn, UserPlus, History, Star, Download } from "lucide-react";

const panelItems = [
  { href: "/panel/logowanie", icon: LogIn, title: "Logowanie", description: "Zaloguj się do swojego konta." },
  { href: "/panel/rejestracja", icon: UserPlus, title: "Rejestracja", description: "Utwórz nowe konto użytkownika." },
  { href: "/panel/historia", icon: History, title: "Historia obliczeń", description: "Przeglądaj historię wykonanych obliczeń." },
  { href: "/panel/ulubione", icon: Star, title: "Ulubione schematy", description: "Twoja kolekcja ulubionych schematów." },
];

export default function UserPanelPage() {
  return (
    <div className="max-w-3xl mx-auto animate-fade-in">
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-slate-500 to-gray-600 rounded-xl flex items-center justify-center">
          <User size={22} className="text-white" />
        </div>
        <div>
          <h1 className="text-2xl font-bold text-[var(--color-text)]">Panel użytkownika</h1>
          <p className="text-sm text-[var(--color-text-secondary)]">Konto, historia, ulubione, eksport danych</p>
        </div>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {panelItems.map((item) => {
          const Icon = item.icon;
          return (
            <Link key={item.href} href={item.href} className="group bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl p-5 card-hover flex items-start gap-4">
              <div className="w-10 h-10 rounded-xl bg-[var(--color-bg)] flex items-center justify-center flex-shrink-0 group-hover:bg-[var(--color-orange)] group-hover:text-white transition-colors">
                <Icon size={20} />
              </div>
              <div>
                <h2 className="font-semibold text-[var(--color-text)] group-hover:text-[var(--color-orange)] transition-colors">{item.title}</h2>
                <p className="text-sm text-[var(--color-text-secondary)]">{item.description}</p>
              </div>
            </Link>
          );
        })}
      </div>

      <div className="mt-6 bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl p-5">
        <h3 className="font-semibold text-[var(--color-text)] mb-3 flex items-center gap-2"><Download size={18} /> Eksport danych</h3>
        <p className="text-sm text-[var(--color-text-secondary)] mb-3">Eksportuj swoje dane do formatu PDF lub Excel.</p>
        <div className="flex gap-2">
          <button className="px-4 py-2 bg-[var(--color-orange)] text-white rounded-lg text-sm hover:opacity-90">Eksportuj PDF</button>
          <button className="px-4 py-2 bg-[var(--color-bg)] border border-[var(--color-border)] rounded-lg text-sm hover:border-[var(--color-orange)]">Eksportuj Excel</button>
        </div>
      </div>
    </div>
  );
}
