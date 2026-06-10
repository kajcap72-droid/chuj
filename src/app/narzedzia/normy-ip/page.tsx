"use client";

import { ipRatings, ikRatings } from "@/data/field-tools";
import { Shield, ArrowLeft } from "lucide-react";
import Link from "next/link";

export default function IPRatingsPage() {
  return (
    <div className="max-w-5xl mx-auto animate-fade-in">
      <Link href="/narzedzia" className="inline-flex items-center gap-1 text-sm text-[var(--color-text-secondary)] hover:text-[var(--color-orange)] mb-4">
        <ArrowLeft size={16} /> Narzędzia
      </Link>
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-gradient-to-br from-emerald-500 to-teal-600 rounded-xl flex items-center justify-center">
          <Shield size={22} className="text-white" />
        </div>
        <h1 className="text-2xl font-bold text-[var(--color-text)]">Normy IP / IK</h1>
      </div>

      <div className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl overflow-hidden mb-6">
        <div className="p-4 bg-[var(--color-navy)] text-white">
          <h2 className="font-semibold">Tabela stopni ochrony IP (IP00 – IP69K)</h2>
          <p className="text-sm text-white/70">Wg PN-EN 60529</p>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="bg-[var(--color-bg)]">
                <th className="text-left p-3 font-medium">Kod IP</th>
                <th className="text-left p-3 font-medium">1. cyfra</th>
                <th className="text-left p-3 font-medium">Ochrona przed ciałami stałymi</th>
                <th className="text-left p-3 font-medium">2. cyfra</th>
                <th className="text-left p-3 font-medium">Ochrona przed wodą</th>
              </tr>
            </thead>
            <tbody>
              {ipRatings.map((ip) => (
                <tr key={ip.code} className="border-t border-[var(--color-border)] hover:bg-[var(--color-bg)] transition-colors">
                  <td className="p-3 font-bold text-[var(--color-orange)]">{ip.code}</td>
                  <td className="p-3">{ip.firstDigit}</td>
                  <td className="p-3 text-[var(--color-text-secondary)]">{ip.solidProtection}</td>
                  <td className="p-3">{ip.secondDigit}</td>
                  <td className="p-3 text-[var(--color-text-secondary)]">{ip.liquidProtection}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <div className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl overflow-hidden">
        <div className="p-4 bg-[var(--color-navy)] text-white">
          <h2 className="font-semibold">Klasy odporności mechanicznej IK</h2>
          <p className="text-sm text-white/70">Wg PN-EN 62262</p>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="bg-[var(--color-bg)]">
                <th className="text-left p-3 font-medium">Klasa IK</th>
                <th className="text-left p-3 font-medium">Energia udaru</th>
                <th className="text-left p-3 font-medium">Opis</th>
              </tr>
            </thead>
            <tbody>
              {ikRatings.map((ik) => (
                <tr key={ik.code} className="border-t border-[var(--color-border)] hover:bg-[var(--color-bg)] transition-colors">
                  <td className="p-3 font-bold text-[var(--color-orange)]">{ik.code}</td>
                  <td className="p-3">{ik.energy}</td>
                  <td className="p-3 text-[var(--color-text-secondary)]">{ik.description}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
