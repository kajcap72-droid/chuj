"use client";

import { useState } from "react";
import { LogIn, Zap } from "lucide-react";
import Link from "next/link";

export default function LoginPage() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  return (
    <div className="max-w-md mx-auto animate-fade-in mt-8">
      <div className="text-center mb-8">
        <div className="w-16 h-16 bg-[var(--color-orange)] rounded-2xl flex items-center justify-center mx-auto mb-4">
          <Zap size={32} className="text-white" />
        </div>
        <h1 className="text-2xl font-bold text-[var(--color-text)]">Zaloguj się</h1>
        <p className="text-sm text-[var(--color-text-secondary)]">Elektryk Wysokich Napięć</p>
      </div>
      <div className="bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl p-6 space-y-4">
        <div>
          <label className="block text-sm font-medium mb-1">Email</label>
          <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="twoj@email.pl" className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
        </div>
        <div>
          <label className="block text-sm font-medium mb-1">Hasło</label>
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} placeholder="••••••••" className="w-full p-2.5 rounded-lg bg-[var(--color-bg)] border border-[var(--color-border)] text-sm" />
        </div>
        <button className="w-full py-3 bg-[var(--color-orange)] text-white rounded-lg font-medium hover:opacity-90 transition-opacity flex items-center justify-center gap-2">
          <LogIn size={18} /> Zaloguj się
        </button>
        <p className="text-center text-sm text-[var(--color-text-secondary)]">
          Nie masz konta? <Link href="/panel/rejestracja" className="text-[var(--color-orange)] hover:underline">Zarejestruj się</Link>
        </p>
      </div>
    </div>
  );
}
