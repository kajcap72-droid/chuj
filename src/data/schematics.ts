import type { SchematicDiagram } from "@/types";

export const schematics: SchematicDiagram[] = [
  {
    id: "oswietlenie-1",
    title: "Instalacja oświetlenia – włącznik pojedynczy",
    category: "Instalacje domowe",
    description: "Podstawowy schemat podłączenia lampy za pomocą wyłącznika pojedynczego. Przewód fazowy (L) prowadzony przez wyłącznik, neutralny (N) bezpośrednio do lampy, PE do obudowy metalowej.",
    components: ["Wyłącznik pojedynczy", "Oprawa oświetleniowa", "Puszka połączeniowa", "Przewód YDYp 3×1.5mm²", "Wyłącznik nadprądowy B10A"],
    svgContent: `<svg viewBox="0 0 600 300" xmlns="http://www.w3.org/2000/svg">
      <defs><marker id="arr1" markerWidth="6" markerHeight="6" refX="6" refY="3" orient="auto"><path d="M0,0 L6,3 L0,6Z" fill="#ff6d00"/></marker></defs>
      <rect x="10" y="60" width="60" height="80" rx="5" fill="none" stroke="#1a237e" stroke-width="2"/>
      <text x="40" y="95" text-anchor="middle" fill="#1a237e" font-size="10">MCB</text>
      <text x="40" y="110" text-anchor="middle" fill="#1a237e" font-size="9">B10A</text>
      <line x1="70" y1="80" x2="180" y2="80" stroke="#ff6d00" stroke-width="2" marker-end="url(#arr1)"/>
      <text x="125" y="73" text-anchor="middle" fill="#ff6d00" font-size="10">L (faza)</text>
      <rect x="180" y="60" width="50" height="40" rx="5" fill="none" stroke="#1a237e" stroke-width="2"/>
      <line x1="195" y1="75" x2="215" y2="85" stroke="#1a237e" stroke-width="2"/>
      <circle cx="195" cy="75" r="3" fill="#1a237e"/>
      <circle cx="218" cy="87" r="3" fill="none" stroke="#1a237e" stroke-width="2"/>
      <text x="205" y="55" text-anchor="middle" fill="#1a237e" font-size="10">Wyłącznik</text>
      <line x1="230" y1="80" x2="400" y2="80" stroke="#ff6d00" stroke-width="2" marker-end="url(#arr1)"/>
      <circle cx="450" cy="100" r="40" fill="none" stroke="#1a237e" stroke-width="2"/>
      <line x1="430" y1="90" x2="470" y2="110" stroke="#1a237e" stroke-width="1.5"/>
      <line x1="430" y1="110" x2="470" y2="90" stroke="#1a237e" stroke-width="1.5"/>
      <text x="450" y="155" text-anchor="middle" fill="#1a237e" font-size="10">Lampa</text>
      <line x1="40" y1="140" x2="40" y2="200" stroke="#0066cc" stroke-width="2"/>
      <line x1="40" y1="200" x2="450" y2="200" stroke="#0066cc" stroke-width="2" marker-end="url(#arr1)"/>
      <line x1="450" y1="200" x2="450" y2="140" stroke="#0066cc" stroke-width="2"/>
      <text x="250" y="220" text-anchor="middle" fill="#0066cc" font-size="10">N (neutralny)</text>
      <line x1="40" y1="200" x2="40" y2="260" stroke="#00aa00" stroke-width="2" stroke-dasharray="8,4"/>
      <line x1="40" y1="260" x2="450" y2="260" stroke="#00aa00" stroke-width="2" stroke-dasharray="8,4"/>
      <text x="250" y="280" text-anchor="middle" fill="#00aa00" font-size="10">PE (ochronny)</text>
    </svg>`,
  },
  {
    id: "oswietlenie-schodowe",
    title: "Instalacja oświetlenia schodowego (przełączniki)",
    category: "Instalacje domowe",
    description: "Schemat sterowania lampą z dwóch miejsc za pomocą łączników schodowych (przełączników). Pozwala na włączanie i wyłączanie oświetlenia z góry i z dołu klatki schodowej.",
    components: ["2× Łącznik schodowy (przełącznik)", "Oprawa oświetleniowa", "Puszki połączeniowe", "Przewód YDYp 3×1.5mm²", "Wyłącznik nadprądowy B10A"],
    svgContent: `<svg viewBox="0 0 600 300" xmlns="http://www.w3.org/2000/svg">
      <rect x="10" y="80" width="50" height="60" rx="5" fill="none" stroke="#1a237e" stroke-width="2"/>
      <text x="35" y="115" text-anchor="middle" fill="#1a237e" font-size="9">B10A</text>
      <line x1="60" y1="100" x2="130" y2="100" stroke="#ff6d00" stroke-width="2"/>
      <text x="95" y="93" text-anchor="middle" fill="#ff6d00" font-size="9">L</text>
      <rect x="130" y="70" width="60" height="60" rx="5" fill="none" stroke="#1a237e" stroke-width="2"/>
      <circle cx="145" cy="100" r="3" fill="#1a237e"/>
      <line x1="145" y1="100" x2="175" y2="85" stroke="#1a237e" stroke-width="2"/>
      <circle cx="178" cy="83" r="3" fill="none" stroke="#1a237e" stroke-width="2"/>
      <circle cx="178" cy="113" r="3" fill="none" stroke="#1a237e" stroke-width="2"/>
      <text x="160" y="55" text-anchor="middle" fill="#1a237e" font-size="9">Łącznik 1</text>
      <line x1="190" y1="83" x2="350" y2="83" stroke="#ff6d00" stroke-width="1.5"/>
      <line x1="190" y1="113" x2="350" y2="113" stroke="#ff6d00" stroke-width="1.5"/>
      <text x="270" y="77" text-anchor="middle" fill="#888" font-size="8">żyła 1</text>
      <text x="270" y="128" text-anchor="middle" fill="#888" font-size="8">żyła 2</text>
      <rect x="350" y="70" width="60" height="60" rx="5" fill="none" stroke="#1a237e" stroke-width="2"/>
      <circle cx="365" cy="83" r="3" fill="none" stroke="#1a237e" stroke-width="2"/>
      <circle cx="365" cy="113" r="3" fill="none" stroke="#1a237e" stroke-width="2"/>
      <line x1="365" y1="83" x2="395" y2="100" stroke="#1a237e" stroke-width="2"/>
      <circle cx="398" cy="100" r="3" fill="#1a237e"/>
      <text x="380" y="55" text-anchor="middle" fill="#1a237e" font-size="9">Łącznik 2</text>
      <line x1="410" y1="100" x2="470" y2="100" stroke="#ff6d00" stroke-width="2"/>
      <circle cx="510" cy="100" r="30" fill="none" stroke="#1a237e" stroke-width="2"/>
      <line x1="495" y1="90" x2="525" y2="110" stroke="#1a237e" stroke-width="1.5"/>
      <line x1="495" y1="110" x2="525" y2="90" stroke="#1a237e" stroke-width="1.5"/>
      <text x="510" y="145" text-anchor="middle" fill="#1a237e" font-size="9">Lampa</text>
      <line x1="35" y1="140" x2="35" y2="230" stroke="#0066cc" stroke-width="2"/>
      <line x1="35" y1="230" x2="510" y2="230" stroke="#0066cc" stroke-width="2"/>
      <line x1="510" y1="230" x2="510" y2="130" stroke="#0066cc" stroke-width="2"/>
      <text x="270" y="250" text-anchor="middle" fill="#0066cc" font-size="9">N (neutralny)</text>
    </svg>`,
  },
  {
    id: "oswietlenie-krzyzowe",
    title: "Instalacja oświetlenia krzyżowego",
    category: "Instalacje domowe",
    description: "Sterowanie oświetleniem z trzech lub więcej punktów. Łączniki schodowe na końcach, łączniki krzyżowe pośrodku. Stosowane na korytarzach z wieloma wejściami.",
    components: ["2× Łącznik schodowy", "1× Łącznik krzyżowy", "Oprawa oświetleniowa", "Puszki połączeniowe", "Przewód YDYp 3×1.5mm²"],
    svgContent: `<svg viewBox="0 0 700 280" xmlns="http://www.w3.org/2000/svg">
      <rect x="10" y="80" width="40" height="50" rx="4" fill="none" stroke="#1a237e" stroke-width="2"/>
      <text x="30" y="110" text-anchor="middle" fill="#1a237e" font-size="8">MCB</text>
      <line x1="50" y1="95" x2="100" y2="95" stroke="#ff6d00" stroke-width="2"/>
      <rect x="100" y="65" width="60" height="60" rx="5" fill="none" stroke="#1a237e" stroke-width="2"/>
      <text x="130" y="55" text-anchor="middle" fill="#1a237e" font-size="9">Schodowy 1</text>
      <circle cx="115" cy="95" r="3" fill="#1a237e"/>
      <line x1="115" y1="95" x2="145" y2="80" stroke="#1a237e" stroke-width="2"/>
      <circle cx="148" cy="78" r="3" fill="none" stroke="#1a237e" stroke-width="2"/>
      <circle cx="148" cy="112" r="3" fill="none" stroke="#1a237e" stroke-width="2"/>
      <line x1="160" y1="78" x2="280" y2="78" stroke="#ff6d00" stroke-width="1.5"/>
      <line x1="160" y1="112" x2="280" y2="112" stroke="#ff6d00" stroke-width="1.5"/>
      <rect x="280" y="60" width="70" height="70" rx="5" fill="#fef3e7" stroke="#ff6d00" stroke-width="2"/>
      <text x="315" y="50" text-anchor="middle" fill="#ff6d00" font-size="9" font-weight="bold">Krzyżowy</text>
      <line x1="295" y1="78" x2="335" y2="112" stroke="#1a237e" stroke-width="1.5"/>
      <line x1="295" y1="112" x2="335" y2="78" stroke="#1a237e" stroke-width="1.5"/>
      <line x1="350" y1="78" x2="460" y2="78" stroke="#ff6d00" stroke-width="1.5"/>
      <line x1="350" y1="112" x2="460" y2="112" stroke="#ff6d00" stroke-width="1.5"/>
      <rect x="460" y="65" width="60" height="60" rx="5" fill="none" stroke="#1a237e" stroke-width="2"/>
      <text x="490" y="55" text-anchor="middle" fill="#1a237e" font-size="9">Schodowy 2</text>
      <circle cx="505" cy="78" r="3" fill="none" stroke="#1a237e" stroke-width="2"/>
      <circle cx="505" cy="112" r="3" fill="none" stroke="#1a237e" stroke-width="2"/>
      <line x1="505" y1="78" x2="475" y2="95" stroke="#1a237e" stroke-width="2"/>
      <circle cx="475" cy="95" r="3" fill="#1a237e"/>
      <line x1="520" y1="95" x2="570" y2="95" stroke="#ff6d00" stroke-width="2"/>
      <circle cx="610" cy="95" r="30" fill="none" stroke="#1a237e" stroke-width="2"/>
      <line x1="595" y1="85" x2="625" y2="105" stroke="#1a237e" stroke-width="1.5"/>
      <line x1="595" y1="105" x2="625" y2="85" stroke="#1a237e" stroke-width="1.5"/>
      <text x="610" y="140" text-anchor="middle" fill="#1a237e" font-size="9">Lampa</text>
      <line x1="30" y1="130" x2="30" y2="220" stroke="#0066cc" stroke-width="2"/>
      <line x1="30" y1="220" x2="610" y2="220" stroke="#0066cc" stroke-width="2"/>
      <line x1="610" y1="220" x2="610" y2="125" stroke="#0066cc" stroke-width="2"/>
      <text x="320" y="245" text-anchor="middle" fill="#0066cc" font-size="9">N (neutralny)</text>
    </svg>`,
  },
  {
    id: "rozdzielnica-1f",
    title: "Rozdzielnica jednofazowa mieszkaniowa",
    category: "Rozdzielnice",
    description: "Typowy schemat rozdzielnicy jednofazowej dla mieszkania. Wyłącznik główny, RCD 30mA, wyłączniki nadprądowe dla poszczególnych obwodów.",
    components: ["Wyłącznik główny 40A", "RCD 40A/30mA typ A", "MCB B10A (oświetlenie × 2)", "MCB B16A (gniazda × 3)", "MCB B16A (pralka)", "MCB B16A (łazienka)", "MCB B25A (kuchnia)", "Szyna PE", "Szyna N", "Ogranicznik przepięć Typ 2"],
    svgContent: `<svg viewBox="0 0 600 400" xmlns="http://www.w3.org/2000/svg">
      <rect x="20" y="10" width="560" height="380" rx="8" fill="none" stroke="#1a237e" stroke-width="2"/>
      <text x="300" y="35" text-anchor="middle" fill="#1a237e" font-size="14" font-weight="bold">Rozdzielnica mieszkaniowa 1-faz</text>
      <rect x="40" y="50" width="80" height="50" rx="5" fill="#e8eaf6" stroke="#1a237e" stroke-width="2"/>
      <text x="80" y="72" text-anchor="middle" fill="#1a237e" font-size="10">Wyłącznik</text>
      <text x="80" y="88" text-anchor="middle" fill="#1a237e" font-size="9">główny 40A</text>
      <line x1="120" y1="75" x2="160" y2="75" stroke="#ff6d00" stroke-width="2"/>
      <rect x="160" y="50" width="60" height="50" rx="5" fill="#fff3e0" stroke="#ff6d00" stroke-width="2"/>
      <text x="190" y="72" text-anchor="middle" fill="#ff6d00" font-size="9">SPD</text>
      <text x="190" y="88" text-anchor="middle" fill="#ff6d00" font-size="8">Typ 2</text>
      <line x1="220" y1="75" x2="260" y2="75" stroke="#ff6d00" stroke-width="2"/>
      <rect x="260" y="50" width="80" height="50" rx="5" fill="#fce4ec" stroke="#c43e00" stroke-width="2"/>
      <text x="300" y="72" text-anchor="middle" fill="#c43e00" font-size="10">RCD</text>
      <text x="300" y="88" text-anchor="middle" fill="#c43e00" font-size="9">40A/30mA A</text>
      <line x1="300" y1="100" x2="300" y2="130" stroke="#ff6d00" stroke-width="2"/>
      <line x1="60" y1="130" x2="540" y2="130" stroke="#ff6d00" stroke-width="3"/>
      <text x="300" y="148" text-anchor="middle" fill="#ff6d00" font-size="9">Szyna zasilająca</text>
      ${[
        { x: 60, label: "Ośw.1", val: "B10A" },
        { x: 130, label: "Ośw.2", val: "B10A" },
        { x: 200, label: "Gn.1", val: "B16A" },
        { x: 270, label: "Gn.2", val: "B16A" },
        { x: 340, label: "Gn.3", val: "B16A" },
        { x: 410, label: "Pralka", val: "B16A" },
        { x: 480, label: "Kuchnia", val: "B25A" },
      ].map((item) => `
        <line x1="${item.x}" y1="130" x2="${item.x}" y2="170" stroke="#ff6d00" stroke-width="1.5"/>
        <rect x="${item.x - 25}" y="170" width="50" height="50" rx="4" fill="none" stroke="#1a237e" stroke-width="1.5"/>
        <text x="${item.x}" y="192" text-anchor="middle" fill="#1a237e" font-size="8">${item.label}</text>
        <text x="${item.x}" y="208" text-anchor="middle" fill="#1a237e" font-size="8">${item.val}</text>
      `).join("")}
      <line x1="40" y1="280" x2="540" y2="280" stroke="#0066cc" stroke-width="2"/>
      <text x="300" y="298" text-anchor="middle" fill="#0066cc" font-size="9">Szyna N (neutralna)</text>
      <line x1="40" y1="330" x2="540" y2="330" stroke="#00aa00" stroke-width="2" stroke-dasharray="8,4"/>
      <text x="300" y="348" text-anchor="middle" fill="#00aa00" font-size="9">Szyna PE (ochronna)</text>
    </svg>`,
  },
  {
    id: "rozdzielnica-3f",
    title: "Rozdzielnica trójfazowa",
    category: "Rozdzielnice",
    description: "Schemat rozdzielnicy trójfazowej z rozdziałem faz na poszczególne obwody, RCD grupowe, ograniczniki przepięć.",
    components: ["Rozłącznik główny 63A 3P", "SPD Typ 2 3+N", "RCD 40A/30mA typ A × 2", "MCB 3P B25A", "MCB 1P B10-16A × 8", "Szyna PE/N"],
    svgContent: `<svg viewBox="0 0 600 350" xmlns="http://www.w3.org/2000/svg">
      <rect x="10" y="5" width="580" height="340" rx="8" fill="none" stroke="#1a237e" stroke-width="2"/>
      <text x="300" y="30" text-anchor="middle" fill="#1a237e" font-size="13" font-weight="bold">Rozdzielnica trójfazowa</text>
      <rect x="30" y="45" width="70" height="45" rx="5" fill="#e8eaf6" stroke="#1a237e" stroke-width="2"/>
      <text x="65" y="65" text-anchor="middle" fill="#1a237e" font-size="9">Rozłącznik</text>
      <text x="65" y="80" text-anchor="middle" fill="#1a237e" font-size="8">63A 3P+N</text>
      <line x1="100" y1="65" x2="130" y2="65" stroke="#ff6d00" stroke-width="2"/>
      <rect x="130" y="45" width="55" height="45" rx="5" fill="#fff3e0" stroke="#ff6d00" stroke-width="2"/>
      <text x="157" y="65" text-anchor="middle" fill="#ff6d00" font-size="9">SPD T2</text>
      <text x="157" y="80" text-anchor="middle" fill="#ff6d00" font-size="8">3+N</text>
      <line x1="65" y1="90" x2="65" y2="110" stroke="#ff6d00" stroke-width="2"/>
      <line x1="30" y1="110" x2="560" y2="110" stroke="#ff0000" stroke-width="2"/>
      <text x="560" y="107" text-anchor="end" fill="#ff0000" font-size="8">L1</text>
      <line x1="30" y1="120" x2="560" y2="120" stroke="#ff6d00" stroke-width="2"/>
      <text x="560" y="117" text-anchor="end" fill="#ff6d00" font-size="8">L2</text>
      <line x1="30" y1="130" x2="560" y2="130" stroke="#1a237e" stroke-width="2"/>
      <text x="560" y="127" text-anchor="end" fill="#1a237e" font-size="8">L3</text>
      <rect x="50" y="155" width="70" height="40" rx="4" fill="#fce4ec" stroke="#c43e00" stroke-width="1.5"/>
      <text x="85" y="175" text-anchor="middle" fill="#c43e00" font-size="8">RCD 1 30mA</text>
      <rect x="300" y="155" width="70" height="40" rx="4" fill="#fce4ec" stroke="#c43e00" stroke-width="1.5"/>
      <text x="335" y="175" text-anchor="middle" fill="#c43e00" font-size="8">RCD 2 30mA</text>
      ${[60, 120, 180, 240].map((x, i) => `
        <rect x="${x - 20}" y="215" width="40" height="35" rx="3" fill="none" stroke="#1a237e" stroke-width="1.5"/>
        <text x="${x}" y="235" text-anchor="middle" fill="#1a237e" font-size="7">B${i < 2 ? '10' : '16'}A</text>
      `).join("")}
      ${[310, 370, 430, 490].map((x, i) => `
        <rect x="${x - 20}" y="215" width="40" height="35" rx="3" fill="none" stroke="#1a237e" stroke-width="1.5"/>
        <text x="${x}" y="235" text-anchor="middle" fill="#1a237e" font-size="7">${i === 3 ? 'C20A' : 'B16A'}</text>
      `).join("")}
      <line x1="30" y1="280" x2="560" y2="280" stroke="#0066cc" stroke-width="2"/>
      <text x="300" y="297" text-anchor="middle" fill="#0066cc" font-size="9">Szyna N</text>
      <line x1="30" y1="310" x2="560" y2="310" stroke="#00aa00" stroke-width="2" stroke-dasharray="6,3"/>
      <text x="300" y="327" text-anchor="middle" fill="#00aa00" font-size="9">Szyna PE</text>
    </svg>`,
  },
  {
    id: "silnik-bezposredni",
    title: "Rozruch bezpośredni silnika",
    category: "Silniki",
    description: "Najprostszy schemat rozruchu silnika trójfazowego. Stycznik główny sterowany przyciskami START/STOP z podtrzymaniem. Przekaźnik termiczny chroni przed przeciążeniem.",
    components: ["Stycznik główny KM1", "Przekaźnik termiczny (bimetaliczny)", "Przycisk START (NO)", "Przycisk STOP (NC)", "Lampka sygnalizacyjna", "Bezpieczniki 3× gG"],
    svgContent: `<svg viewBox="0 0 500 350" xmlns="http://www.w3.org/2000/svg">
      <text x="250" y="20" text-anchor="middle" fill="#1a237e" font-size="13" font-weight="bold">Rozruch bezpośredni – obwód sterowania</text>
      <line x1="50" y1="40" x2="50" y2="310" stroke="#ff6d00" stroke-width="2"/>
      <text x="50" y="325" text-anchor="middle" fill="#ff6d00" font-size="10">L1</text>
      <line x1="400" y1="40" x2="400" y2="310" stroke="#0066cc" stroke-width="2"/>
      <text x="400" y="325" text-anchor="middle" fill="#0066cc" font-size="10">N</text>
      <line x1="50" y1="60" x2="100" y2="60" stroke="#1a237e" stroke-width="1.5"/>
      <rect x="100" y="45" width="60" height="30" rx="3" fill="none" stroke="#c43e00" stroke-width="2"/>
      <text x="130" y="65" text-anchor="middle" fill="#c43e00" font-size="9">STOP (NC)</text>
      <line x1="160" y1="60" x2="200" y2="60" stroke="#1a237e" stroke-width="1.5"/>
      <rect x="200" y="45" width="60" height="30" rx="3" fill="none" stroke="#00aa00" stroke-width="2"/>
      <text x="230" y="65" text-anchor="middle" fill="#00aa00" font-size="9">START (NO)</text>
      <line x1="260" y1="60" x2="320" y2="60" stroke="#1a237e" stroke-width="1.5"/>
      <rect x="320" y="40" width="40" height="40" rx="3" fill="#e8eaf6" stroke="#1a237e" stroke-width="2"/>
      <text x="340" y="65" text-anchor="middle" fill="#1a237e" font-size="9">KM1</text>
      <line x1="360" y1="60" x2="400" y2="60" stroke="#1a237e" stroke-width="1.5"/>
      <line x1="200" y1="90" x2="200" y2="60" stroke="#1a237e" stroke-width="1" stroke-dasharray="4,2"/>
      <line x1="200" y1="90" x2="320" y2="90" stroke="#1a237e" stroke-width="1.5"/>
      <line x1="320" y1="90" x2="320" y2="60" stroke="#1a237e" stroke-width="1.5"/>
      <text x="260" y="106" text-anchor="middle" fill="#888" font-size="8">Podtrzymanie KM1</text>
      <text x="250" y="160" text-anchor="middle" fill="#1a237e" font-size="12" font-weight="bold">Obwód siłowy</text>
      <line x1="80" y1="180" x2="80" y2="280" stroke="#ff0000" stroke-width="2"/>
      <line x1="180" y1="180" x2="180" y2="280" stroke="#ff6d00" stroke-width="2"/>
      <line x1="280" y1="180" x2="280" y2="280" stroke="#1a237e" stroke-width="2"/>
      <text x="80" y="175" text-anchor="middle" fill="#ff0000" font-size="9">L1</text>
      <text x="180" y="175" text-anchor="middle" fill="#ff6d00" font-size="9">L2</text>
      <text x="280" y="175" text-anchor="middle" fill="#1a237e" font-size="9">L3</text>
      <rect x="55" y="210" width="250" height="30" rx="4" fill="#e8eaf6" stroke="#1a237e" stroke-width="2"/>
      <text x="180" y="230" text-anchor="middle" fill="#1a237e" font-size="10">Stycznik KM1</text>
      <rect x="55" y="255" width="250" height="25" rx="4" fill="#fff3e0" stroke="#ff6d00" stroke-width="1.5"/>
      <text x="180" y="272" text-anchor="middle" fill="#ff6d00" font-size="9">Przekaźnik termiczny</text>
      <circle cx="180" cy="310" r="20" fill="none" stroke="#1a237e" stroke-width="2"/>
      <text x="180" y="315" text-anchor="middle" fill="#1a237e" font-size="10">M</text>
      <text x="180" y="340" text-anchor="middle" fill="#888" font-size="8">3~</text>
    </svg>`,
  },
  {
    id: "silnik-gwiazda-trojkat",
    title: "Rozruch gwiazda-trójkąt (Y/Δ)",
    category: "Silniki",
    description: "Rozruch silnika w układzie gwiazda z przełączeniem na trójkąt po osiągnięciu prędkości. Prąd rozruchowy zredukowany do 1/3. Wymaga 6 wyprowadzeń z silnika.",
    components: ["Stycznik główny KM1", "Stycznik gwiazdy KM2", "Stycznik trójkąta KM3", "Przekaźnik czasowy", "Przekaźnik termiczny", "Blokada mechaniczna KM2/KM3"],
    svgContent: `<svg viewBox="0 0 550 350" xmlns="http://www.w3.org/2000/svg">
      <text x="275" y="20" text-anchor="middle" fill="#1a237e" font-size="13" font-weight="bold">Rozruch Y/Δ – schemat ideowy</text>
      <line x1="100" y1="45" x2="100" y2="80" stroke="#ff0000" stroke-width="2"/>
      <line x1="200" y1="45" x2="200" y2="80" stroke="#ff6d00" stroke-width="2"/>
      <line x1="300" y1="45" x2="300" y2="80" stroke="#1a237e" stroke-width="2"/>
      <text x="100" y="40" text-anchor="middle" font-size="10" fill="#ff0000">L1</text>
      <text x="200" y="40" text-anchor="middle" font-size="10" fill="#ff6d00">L2</text>
      <text x="300" y="40" text-anchor="middle" font-size="10" fill="#1a237e">L3</text>
      <rect x="70" y="80" width="260" height="30" rx="4" fill="#e8eaf6" stroke="#1a237e" stroke-width="2"/>
      <text x="200" y="100" text-anchor="middle" fill="#1a237e" font-size="10">KM1 – Stycznik główny</text>
      <line x1="100" y1="110" x2="100" y2="140" stroke="#ff0000" stroke-width="2"/>
      <line x1="200" y1="110" x2="200" y2="140" stroke="#ff6d00" stroke-width="2"/>
      <line x1="300" y1="110" x2="300" y2="140" stroke="#1a237e" stroke-width="2"/>
      <rect x="70" y="140" width="260" height="25" rx="4" fill="#fff3e0" stroke="#ff6d00" stroke-width="1.5"/>
      <text x="200" y="157" text-anchor="middle" fill="#ff6d00" font-size="9">Przekaźnik termiczny</text>
      <line x1="100" y1="165" x2="100" y2="200" stroke="#ff0000" stroke-width="2"/>
      <line x1="200" y1="165" x2="200" y2="200" stroke="#ff6d00" stroke-width="2"/>
      <line x1="300" y1="165" x2="300" y2="200" stroke="#1a237e" stroke-width="2"/>
      <text x="100" y="215" text-anchor="middle" font-size="9" fill="#1a237e">U1</text>
      <text x="200" y="215" text-anchor="middle" font-size="9" fill="#1a237e">V1</text>
      <text x="300" y="215" text-anchor="middle" font-size="9" fill="#1a237e">W1</text>
      <circle cx="200" cy="260" r="30" fill="none" stroke="#1a237e" stroke-width="2"/>
      <text x="200" y="265" text-anchor="middle" fill="#1a237e" font-size="12">M</text>
      <text x="200" y="305" text-anchor="middle" fill="#888" font-size="9">3~ (6 zacisków)</text>
      <text x="100" y="285" text-anchor="middle" font-size="9" fill="#1a237e">U2</text>
      <text x="200" y="300" text-anchor="middle" font-size="9" fill="#1a237e">V2</text>
      <text x="300" y="285" text-anchor="middle" font-size="9" fill="#1a237e">W2</text>
      <rect x="370" y="80" width="120" height="40" rx="4" fill="#e8f5e9" stroke="#00aa00" stroke-width="2"/>
      <text x="430" y="100" text-anchor="middle" fill="#00aa00" font-size="9">KM2 – Gwiazda Y</text>
      <text x="430" y="115" text-anchor="middle" fill="#888" font-size="8">Zwiera U2,V2,W2</text>
      <rect x="370" y="140" width="120" height="40" rx="4" fill="#fce4ec" stroke="#c43e00" stroke-width="2"/>
      <text x="430" y="160" text-anchor="middle" fill="#c43e00" font-size="9">KM3 – Trójkąt Δ</text>
      <text x="430" y="175" text-anchor="middle" fill="#888" font-size="8">Łączy U1-W2, V1-U2...</text>
      <rect x="370" y="200" width="120" height="35" rx="4" fill="#e3f2fd" stroke="#1565c0" stroke-width="1.5"/>
      <text x="430" y="222" text-anchor="middle" fill="#1565c0" font-size="9">Timer: 5-10s Y→Δ</text>
    </svg>`,
  },
  {
    id: "pv-falownik",
    title: "Instalacja fotowoltaiczna z falownikiem",
    category: "Fotowoltaika",
    description: "Schemat blokowy instalacji fotowoltaicznej on-grid. Panele PV → falownik stringowy → rozdzielnica AC → sieć. Zabezpieczenia DC i AC.",
    components: ["Panele PV (stringi)", "Rozłącznik DC", "SPD DC Typ 2", "Falownik stringowy", "Wyłącznik AC", "RCD typ A 30mA", "SPD AC Typ 2", "Licznik dwukierunkowy"],
    svgContent: `<svg viewBox="0 0 650 300" xmlns="http://www.w3.org/2000/svg">
      <text x="325" y="20" text-anchor="middle" fill="#1a237e" font-size="13" font-weight="bold">Instalacja PV on-grid</text>
      <rect x="20" y="60" width="100" height="80" rx="5" fill="#fff9c4" stroke="#f9a825" stroke-width="2"/>
      <text x="70" y="95" text-anchor="middle" fill="#f9a825" font-size="10">☀ Panele PV</text>
      <text x="70" y="115" text-anchor="middle" fill="#888" font-size="8">String 1-2</text>
      <text x="70" y="130" text-anchor="middle" fill="#888" font-size="8">DC 300-600V</text>
      <line x1="120" y1="100" x2="155" y2="100" stroke="#c43e00" stroke-width="2"/>
      <rect x="155" y="75" width="50" height="50" rx="4" fill="none" stroke="#c43e00" stroke-width="1.5"/>
      <text x="180" y="97" text-anchor="middle" fill="#c43e00" font-size="8">Rozł.</text>
      <text x="180" y="112" text-anchor="middle" fill="#c43e00" font-size="8">DC</text>
      <line x1="205" y1="100" x2="235" y2="100" stroke="#c43e00" stroke-width="2"/>
      <rect x="235" y="75" width="45" height="50" rx="4" fill="#fff3e0" stroke="#ff6d00" stroke-width="1.5"/>
      <text x="257" y="97" text-anchor="middle" fill="#ff6d00" font-size="8">SPD</text>
      <text x="257" y="112" text-anchor="middle" fill="#ff6d00" font-size="7">DC T2</text>
      <line x1="280" y1="100" x2="310" y2="100" stroke="#c43e00" stroke-width="2"/>
      <rect x="310" y="55" width="90" height="90" rx="8" fill="#e8eaf6" stroke="#1a237e" stroke-width="2"/>
      <text x="355" y="90" text-anchor="middle" fill="#1a237e" font-size="11" font-weight="bold">Falownik</text>
      <text x="355" y="107" text-anchor="middle" fill="#888" font-size="8">DC → AC</text>
      <text x="355" y="122" text-anchor="middle" fill="#888" font-size="8">230/400V</text>
      <line x1="310" y1="100" x2="280" y2="100" stroke="#c43e00" stroke-width="1"/>
      <text x="295" y="65" text-anchor="middle" fill="#c43e00" font-size="9">DC</text>
      <line x1="400" y1="100" x2="430" y2="100" stroke="#ff6d00" stroke-width="2"/>
      <text x="415" y="65" text-anchor="middle" fill="#ff6d00" font-size="9">AC</text>
      <rect x="430" y="75" width="45" height="50" rx="4" fill="none" stroke="#1a237e" stroke-width="1.5"/>
      <text x="452" y="95" text-anchor="middle" fill="#1a237e" font-size="8">MCB</text>
      <text x="452" y="110" text-anchor="middle" fill="#1a237e" font-size="7">AC</text>
      <line x1="475" y1="100" x2="500" y2="100" stroke="#ff6d00" stroke-width="2"/>
      <rect x="500" y="75" width="45" height="50" rx="4" fill="#fce4ec" stroke="#c43e00" stroke-width="1.5"/>
      <text x="522" y="95" text-anchor="middle" fill="#c43e00" font-size="8">RCD</text>
      <text x="522" y="110" text-anchor="middle" fill="#c43e00" font-size="7">A 30mA</text>
      <line x1="545" y1="100" x2="575" y2="100" stroke="#ff6d00" stroke-width="2"/>
      <rect x="575" y="70" width="60" height="60" rx="5" fill="none" stroke="#1a237e" stroke-width="2"/>
      <text x="605" y="95" text-anchor="middle" fill="#1a237e" font-size="8">Licznik</text>
      <text x="605" y="110" text-anchor="middle" fill="#1a237e" font-size="7">2-kier.</text>
      <line x1="605" y1="130" x2="605" y2="180" stroke="#1a237e" stroke-width="2"/>
      <rect x="575" y="180" width="60" height="40" rx="5" fill="#e8eaf6" stroke="#1a237e" stroke-width="2"/>
      <text x="605" y="205" text-anchor="middle" fill="#1a237e" font-size="9">SIEĆ</text>
      <rect x="310" y="200" width="90" height="50" rx="5" fill="#e3f2fd" stroke="#1565c0" stroke-width="1.5"/>
      <text x="355" y="222" text-anchor="middle" fill="#1565c0" font-size="9">Rozdzielnica</text>
      <text x="355" y="238" text-anchor="middle" fill="#1565c0" font-size="8">dom / firma</text>
      <line x1="355" y1="145" x2="355" y2="200" stroke="#1a237e" stroke-width="1.5" stroke-dasharray="4,2"/>
    </svg>`,
  },
];

export const schematicCategories = [
  "Instalacje domowe",
  "Rozdzielnice",
  "Silniki",
  "Fotowoltaika",
];
