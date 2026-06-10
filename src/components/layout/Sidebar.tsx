"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useState } from "react";
import {
  BookOpen,
  Calculator,
  Cable,
  CircuitBoard,
  Shield,
  Bot,
  Wrench,
  User,
  Home,
  ChevronLeft,
  ChevronRight,
  Zap,
  Menu,
  X,
} from "lucide-react";

const navItems = [
  { href: "/", label: "Strona główna", icon: Home },
  { href: "/baza-wiedzy", label: "Baza wiedzy", icon: BookOpen },
  { href: "/kalkulatory", label: "Kalkulatory", icon: Calculator },
  { href: "/schematy", label: "Schematy", icon: CircuitBoard },
  { href: "/przewody", label: "Przewody i kable", icon: Cable },
  { href: "/zabezpieczenia", label: "Zabezpieczenia", icon: Shield },
  { href: "/asystent", label: "Asystent AI", icon: Bot },
  { href: "/narzedzia", label: "Narzędzia terenowe", icon: Wrench },
  { href: "/panel", label: "Panel użytkownika", icon: User },
];

export function Sidebar() {
  const pathname = usePathname();
  const [collapsed, setCollapsed] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);

  return (
    <>
      {/* Mobile menu button */}
      <button
        onClick={() => setMobileOpen(true)}
        className="fixed top-4 left-4 z-50 md:hidden bg-[var(--color-navy)] text-white p-2 rounded-lg shadow-lg"
        aria-label="Otwórz menu"
      >
        <Menu size={24} />
      </button>

      {/* Mobile overlay */}
      {mobileOpen && (
        <div
          className="fixed inset-0 bg-black/50 z-40 md:hidden"
          onClick={() => setMobileOpen(false)}
        />
      )}

      {/* Sidebar */}
      <aside
        className={`fixed top-0 left-0 h-full z-50 bg-[var(--color-navy-dark)] text-white transition-all duration-300 flex flex-col
          ${collapsed ? "w-16" : "w-64"}
          ${mobileOpen ? "translate-x-0" : "-translate-x-full md:translate-x-0"}
        `}
      >
        {/* Header */}
        <div className={`flex items-center gap-3 p-4 border-b border-white/10 ${collapsed ? "justify-center" : ""}`}>
          <div className="flex-shrink-0 w-8 h-8 bg-[var(--color-orange)] rounded-lg flex items-center justify-center">
            <Zap size={18} className="text-white" />
          </div>
          {!collapsed && (
            <div className="min-w-0">
              <h1 className="font-bold text-sm leading-tight truncate">Elektryk</h1>
              <p className="text-[10px] text-orange-300 truncate">Wysokich Napięć</p>
            </div>
          )}
          <button
            onClick={() => setMobileOpen(false)}
            className="md:hidden ml-auto text-white/60 hover:text-white"
            aria-label="Zamknij menu"
          >
            <X size={20} />
          </button>
        </div>

        {/* Navigation */}
        <nav className="flex-1 py-2 overflow-y-auto">
          {navItems.map((item) => {
            const isActive = pathname === item.href || (item.href !== "/" && pathname.startsWith(item.href));
            const Icon = item.icon;
            return (
              <Link
                key={item.href}
                href={item.href}
                onClick={() => setMobileOpen(false)}
                className={`flex items-center gap-3 px-4 py-3 mx-2 rounded-lg transition-all text-sm
                  ${isActive
                    ? "bg-[var(--color-orange)] text-white shadow-lg"
                    : "text-white/70 hover:text-white hover:bg-white/10"
                  }
                  ${collapsed ? "justify-center px-2" : ""}
                `}
                title={collapsed ? item.label : undefined}
              >
                <Icon size={20} className="flex-shrink-0" />
                {!collapsed && <span className="truncate">{item.label}</span>}
              </Link>
            );
          })}
        </nav>

        {/* Collapse toggle (desktop only) */}
        <button
          onClick={() => setCollapsed(!collapsed)}
          className="hidden md:flex items-center justify-center p-3 border-t border-white/10 text-white/50 hover:text-white transition-colors"
          aria-label={collapsed ? "Rozwiń" : "Zwiń"}
        >
          {collapsed ? <ChevronRight size={18} /> : <ChevronLeft size={18} />}
        </button>
      </aside>

      {/* Spacer */}
      <div className={`hidden md:block flex-shrink-0 transition-all duration-300 ${collapsed ? "w-16" : "w-64"}`} />
    </>
  );
}
