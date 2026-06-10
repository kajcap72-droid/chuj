"use client";

import { useState, useRef, useEffect } from "react";
import { Bot, Send, User, Zap } from "lucide-react";
import { knowledgeArticles } from "@/data/knowledge";

interface Message {
  role: "user" | "assistant";
  content: string;
}

function findRelevantKnowledge(query: string): string {
  const q = query.toLowerCase();
  const relevant = knowledgeArticles.filter(
    (a) =>
      a.title.toLowerCase().includes(q) ||
      a.tags.some((t) => q.includes(t.toLowerCase())) ||
      a.content.toLowerCase().includes(q)
  );

  if (relevant.length > 0) {
    return relevant
      .slice(0, 2)
      .map((a) => `**${a.title}**\n${a.content.slice(0, 500)}...`)
      .join("\n\n---\n\n");
  }

  const keywords = [
    { words: ["spadek", "napięci", "voltage", "drop"], response: "Spadek napięcia obliczamy ze wzoru:\n\n**Δu = (2 × ρ × L × I) / S** (jednofazowy)\n**Δu = (√3 × ρ × L × I) / S** (trójfazowy)\n\nGdzie: ρ = rezystywność (Cu: 0.0175, Al: 0.028 Ω·mm²/m), L = długość [m], I = prąd [A], S = przekrój [mm²]\n\n**Dopuszczalny spadek wg PN-HD 60364:**\n- Oświetlenie: max 3%\n- Inne obwody: max 5%\n\nSkorzystaj z kalkulatora spadku napięcia w zakładce Kalkulatory!" },
    { words: ["rcd", "różnicow", "różnicowoprąd"], response: "**Dobór RCD (wyłącznika różnicowoprądowego):**\n\n- **Typ AC** – tylko prąd sinusoidalny (starsze instalacje)\n- **Typ A** – standard w nowych instalacjach (sinusoidalny + pulsujący DC)\n- **Typ F** – falowniki jednofazowe, pompy ciepła\n- **Typ B** – stacje ładowania EV, falowniki 3-faz\n\n**Prądy różnicowe:**\n- 30mA – ochrona osób (obowiązkowa w łazienkach, na zewnątrz)\n- 100-300mA – ochrona przeciwpożarowa\n- 500mA – ochrona przewodów\n\nSzczegóły w zakładce Zabezpieczenia!" },
    { words: ["przewód", "kabel", "przekrój", "dobr"], response: "**Zasada doboru przewodu:**\n\n1. Oblicz prąd: I = P / (U × cosφ) [1-faz] lub P / (√3 × U × cosφ) [3-faz]\n2. Dobierz zabezpieczenie: I_b ≤ I_n ≤ I_z\n3. Sprawdź spadek napięcia: ≤ 3% (oświetlenie) / ≤ 5% (inne)\n\n**Popularne przekroje:**\n- 1.5 mm² → oświetlenie (B10A)\n- 2.5 mm² → gniazda (B16A)\n- 4 mm² → kuchnia, pralka (B25A)\n- 6 mm² → piekarnik, płyta (B32A)\n\nSkorzystaj z kalkulatora w zakładce Kalkulatory!" },
    { words: ["silnik", "gwiazda", "trójkąt", "rozruch"], response: "**Rozruch silnika gwiazda-trójkąt (Y/Δ):**\n\n1. Start w gwiazdzie (Y): napięcie na uzwojeniu = U_L/√3, prąd rozruchu ~2× I_n\n2. Po 5-10s przełączenie na trójkąt (Δ): pełne napięcie na uzwojeniu\n3. Prąd rozruchu: ~1/3 prądu rozruchu bezpośredniego\n\n**Wymagania:** Silnik musi mieć 6 wyprowadzeń (U1,V1,W1,U2,V2,W2)\n**Zabezpieczenia:** Styczniki KM1 (główny), KM2 (Y), KM3 (Δ) + przekaźnik czasowy\n\nSchemat w zakładce Schematy!" },
    { words: ["fotowoltai", "pv", "panel", "solar", "falownik"], response: "**Instalacja fotowoltaiczna – najważniejsze:**\n\n- 1 kWp ≈ 4-5 m² dachu\n- Roczna produkcja w PL: 950-1100 kWh/kWp\n- Optymalny kąt: 30-35°, azymut: południe\n\n**Zabezpieczenia DC:**\n- Rozłącznik DC\n- SPD Typ 2 DC\n- Bezpieczniki stringowe\n\n**Zabezpieczenia AC:**\n- MCB + RCD typ A (lub B dla 3-faz falowników)\n- SPD Typ 2 AC\n\nSzczegóły w Bazie wiedzy i Kalkulatorze fotowoltaicznym!" },
    { words: ["norma", "przepis", "pn-hd", "pn-en"], response: "**Główne normy elektryczne:**\n\n- **PN-HD 60364** – Instalacje niskiego napięcia (fundamentalna)\n- **PN-EN 61439** – Rozdzielnice i sterownice\n- **PN-EN 62305** – Ochrona odgromowa\n- **N SEP-E-002** – Instalacje mieszkaniowe\n- **PN-EN 62446** – Sprawdzanie instalacji PV\n- **IEC 61851** – Stacje ładowania EV\n\nSzczegóły w zakładce Baza wiedzy!" },
  ];

  for (const kw of keywords) {
    if (kw.words.some((w) => q.includes(w))) {
      return kw.response;
    }
  }

  return "Dziękuję za pytanie! Jestem asystentem AI specjalizującym się w elektryce. Mogę pomóc z:\n\n- Doborem przewodów i zabezpieczeń\n- Obliczeniami elektrycznymi (spadek napięcia, moc, obciążalność)\n- Normami i przepisami (PN-HD 60364, PN-EN 61439)\n- Schematami instalacji\n- Fotowoltaiką i stacjami ładowania EV\n\nZadaj pytanie dotyczące konkretnego zagadnienia, a postaram się pomóc! Możesz też skorzystać z kalkulatorów i bazy wiedzy dostępnych w menu bocznym.";
}

export default function AssistantPage() {
  const [messages, setMessages] = useState<Message[]>([
    {
      role: "assistant",
      content: "Witaj! Jestem asystentem AI dla elektryków. Mogę pomóc z pytaniami dotyczącymi:\n\n• Doboru przewodów i zabezpieczeń\n• Obliczeń elektrycznych\n• Norm i przepisów\n• Schematów instalacji\n• Fotowoltaiki i stacji ładowania EV\n\nZadaj mi pytanie!",
    },
  ]);
  const [input, setInput] = useState("");
  const messagesEndRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages]);

  const handleSend = () => {
    if (!input.trim()) return;
    const userMessage: Message = { role: "user", content: input.trim() };
    setMessages((prev) => [...prev, userMessage]);
    setInput("");

    setTimeout(() => {
      const response = findRelevantKnowledge(input.trim());
      setMessages((prev) => [...prev, { role: "assistant", content: response }]);
    }, 500);
  };

  return (
    <div className="max-w-3xl mx-auto animate-fade-in h-[calc(100vh-120px)] flex flex-col">
      <div className="flex items-center gap-3 mb-4">
        <div className="w-10 h-10 bg-gradient-to-br from-cyan-500 to-blue-600 rounded-xl flex items-center justify-center">
          <Bot size={22} className="text-white" />
        </div>
        <div>
          <h1 className="text-2xl font-bold text-[var(--color-text)]">Asystent AI</h1>
          <p className="text-sm text-[var(--color-text-secondary)]">Twój wirtualny ekspert elektryczny</p>
        </div>
      </div>

      <div className="flex-1 overflow-y-auto space-y-4 mb-4 bg-[var(--color-card)] border border-[var(--color-border)] rounded-xl p-4">
        {messages.map((msg, i) => (
          <div key={i} className={`flex gap-3 ${msg.role === "user" ? "flex-row-reverse" : ""}`}>
            <div className={`w-8 h-8 rounded-lg flex items-center justify-center flex-shrink-0 ${
              msg.role === "user" ? "bg-[var(--color-navy)]" : "bg-gradient-to-br from-cyan-500 to-blue-600"
            }`}>
              {msg.role === "user" ? <User size={16} className="text-white" /> : <Zap size={16} className="text-white" />}
            </div>
            <div className={`max-w-[80%] rounded-xl px-4 py-3 text-sm whitespace-pre-line ${
              msg.role === "user"
                ? "bg-[var(--color-navy)] text-white"
                : "bg-[var(--color-bg)] text-[var(--color-text)]"
            }`}>
              {msg.content}
            </div>
          </div>
        ))}
        <div ref={messagesEndRef} />
      </div>

      <div className="flex gap-2">
        <input
          type="text"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={(e) => e.key === "Enter" && handleSend()}
          placeholder="Zadaj pytanie... np. Jak dobrać przewód?"
          className="flex-1 p-3 rounded-xl bg-[var(--color-card)] border border-[var(--color-border)] text-sm focus:ring-2 focus:ring-[var(--color-orange)] outline-none"
        />
        <button
          onClick={handleSend}
          className="px-4 py-3 bg-[var(--color-orange)] text-white rounded-xl hover:opacity-90 transition-opacity"
        >
          <Send size={20} />
        </button>
      </div>
    </div>
  );
}
