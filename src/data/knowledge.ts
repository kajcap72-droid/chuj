import type { KnowledgeArticle } from "@/types";

export const knowledgeArticles: KnowledgeArticle[] = [
  {
    id: "pn-hd-60364",
    title: "PN-HD 60364 – Instalacje elektryczne niskiego napięcia",
    category: "Normy elektryczne",
    norm: "PN-HD 60364",
    tags: ["norma", "instalacje", "niskie napięcie", "bezpieczeństwo"],
    content: `Norma PN-HD 60364 jest podstawowym dokumentem normalizacyjnym dotyczącym instalacji elektrycznych niskiego napięcia. Obejmuje wymagania dotyczące projektowania, wykonywania i sprawdzania instalacji elektrycznych.

**Zakres normy:**
- Część 1: Zasady podstawowe, ustalanie ogólnych charakterystyk, definicje
- Część 4: Ochrona dla zapewnienia bezpieczeństwa
- Część 5: Dobór i montaż wyposażenia elektrycznego
- Część 6: Sprawdzanie
- Część 7: Wymagania dotyczące specjalnych instalacji lub lokalizacji

**Kluczowe wymagania:**
- Ochrona przed porażeniem prądem elektrycznym
- Ochrona przed skutkami termicznymi
- Ochrona przed prądem przetężeniowym
- Ochrona przed przepięciami
- Ochrona przed obniżeniem napięcia

**Wymagania dotyczące spadku napięcia:**
- Dla instalacji oświetleniowych: max 3%
- Dla pozostałych instalacji: max 5%
- Dla instalacji tymczasowych: max 4%`,
  },
  {
    id: "pn-en-61439",
    title: "PN-EN 61439 – Rozdzielnice i sterownice niskonapięciowe",
    category: "Normy elektryczne",
    norm: "PN-EN 61439",
    tags: ["norma", "rozdzielnice", "sterownice", "aparatura"],
    content: `Norma PN-EN 61439 określa wymagania dla rozdzielnic i sterownic niskonapięciowych (ASSEMBLIES).

**Struktura normy:**
- Część 1: Postanowienia ogólne
- Część 2: Rozdzielnice i sterownice do rozdziału energii (PSC)
- Część 3: Rozdzielnice tablicowe (DBO)
- Część 4: Zestawy do placów budowy (ACS)
- Część 5: Zestawy do dystrybucji mocy w sieciach publicznych

**Wymagania konstrukcyjne:**
- Stopień ochrony IP minimum IP30 (wewnątrz)
- Odporność na korozję
- Wytrzymałość mechaniczna IK07 min.
- Bariera ochronna przed dotykiem części czynnych

**Weryfikacja projektu obejmuje:**
- Wytrzymałość materiałów i części na korozję
- Właściwości izolacyjne
- Nagrzewanie się
- Wytrzymałość zwarciowa
- Skuteczność obwodu ochronnego`,
  },
  {
    id: "pn-en-62305",
    title: "PN-EN 62305 – Ochrona odgromowa",
    category: "Normy elektryczne",
    norm: "PN-EN 62305",
    tags: ["norma", "ochrona odgromowa", "piorunochrony", "LPS"],
    content: `Norma PN-EN 62305 określa wymagania dotyczące ochrony odgromowej obiektów budowlanych i instalacji.

**Struktura normy:**
- Część 1: Zasady ogólne
- Część 2: Zarządzanie ryzykiem
- Część 3: Uszkodzenia fizyczne obiektów i zagrożenie życia
- Część 4: Urządzenia elektryczne i elektroniczne w obiektach

**Klasy LPS (Lightning Protection System):**
- Klasa I: Najwyższy poziom ochrony (E=0.98)
- Klasa II: Wysoki poziom ochrony (E=0.95)
- Klasa III: Standardowy poziom (E=0.90)
- Klasa IV: Podstawowy poziom (E=0.80)

**Elementy systemu ochrony odgromowej:**
- Zwody (poziome, pionowe, siatkowe)
- Przewody odprowadzające
- Uziomu (fundamentowe, otokowe, pionowe)
- Ograniczniki przepięć (SPD Typ 1, 2, 3)`,
  },
  {
    id: "uklady-sieci",
    title: "Układy sieci TN-C, TN-S, TN-C-S, TT, IT",
    category: "Podstawy elektryki",
    tags: ["układy sieci", "TN-C", "TN-S", "TN-C-S", "TT", "IT", "uziemienie"],
    content: `**Układ TN-C**
Przewód neutralny (N) i ochronny (PE) są połączone w jeden przewód PEN. Stosowany w starych instalacjach. Nie wolno stosować w obwodach z przewodem o przekroju < 10mm² Cu lub 16mm² Al.

**Układ TN-S**
Oddzielne przewody N i PE w całej instalacji. Najbezpieczniejszy układ, wymagany w nowych instalacjach. Obowiązkowy w obwodach z RCD.

**Układ TN-C-S**
Kombinacja TN-C i TN-S. Przewód PEN rozdzielany na N i PE w rozdzielnicy głównej. Najczęściej stosowany w Polsce.

**Układ TT**
Punkt neutralny źródła uziemiony bezpośrednio. Odbiorcy mają własne uziemienie. Stosowany w instalacjach wiejskich i tymczasowych. Wymagane RCD.

**Układ IT**
Źródło odizolowane od ziemi lub uziemione przez dużą impedancję. Stosowany w szpitalach, kopalniach, instalacjach wymagających ciągłości zasilania. Wymaga nadzoru izolacji (IMD).`,
  },
  {
    id: "ochrona-przeciwporazeniowa",
    title: "Ochrona przeciwporażeniowa",
    category: "Ochrona przeciwporażeniowa",
    tags: ["ochrona", "porażenie", "SELV", "PELV", "RCD", "samoczynne wyłączanie"],
    content: `**Ochrona podstawowa (przed dotykiem bezpośrednim):**
- Izolacja części czynnych
- Ogrodzenia i obudowy (min. IP2X lub IPXXB)
- Przeszkody (tylko w miejscach dostępnych dla osób wykwalifikowanych)
- Umieszczenie poza zasięgiem ręki

**Ochrona przy uszkodzeniu (przed dotykiem pośrednim):**
- Samoczynne wyłączanie zasilania (najczęściej stosowana)
- Izolacja podwójna lub wzmocniona (klasa II)
- Separacja elektryczna
- Bardzo niskie napięcie SELV/PELV

**Czasy wyłączania (TN, napięcie fazowe 230V):**
- Obwody 32A: max 0.4s
- Obwody rozdzielcze: max 5s

**Wyłącznik różnicowoprądowy (RCD):**
- IΔn = 30mA: ochrona uzupełniająca (obowiązkowa w łazienkach, na zewnątrz)
- IΔn = 100-300mA: ochrona przeciwpożarowa
- IΔn = 500mA: ochrona przewodów przed uszkodzeniem izolacji`,
  },
  {
    id: "instalacje-jednofazowe",
    title: "Instalacje jednofazowe 230V",
    category: "Instalacje jednofazowe",
    tags: ["jednofazowe", "230V", "obwody", "mieszkanie"],
    content: `**Parametry zasilania jednofazowego:**
- Napięcie nominalne: 230V AC (±10%)
- Częstotliwość: 50Hz
- Moc przyłączeniowa typowa: 5-14 kW

**Obwody w instalacji mieszkaniowej:**
- Oświetlenie: przewód 1.5mm², zabezpieczenie B10A
- Gniazda ogólne: przewód 2.5mm², zabezpieczenie B16A
- Kuchnia (kuchenka): przewód 4-6mm², zabezpieczenie B25-32A
- Pralka/zmywarka: oddzielny obwód 2.5mm², B16A + RCD 30mA
- Łazienka: oddzielny obwód z RCD 30mA

**Wymagania minimalne dla mieszkania (wg N SEP-E-002):**
- Min. 2 obwody oświetleniowe
- Min. 3 obwody gniazdkowe
- Oddzielne obwody dla urządzeń > 2kW
- Oddzielny obwód dla łazienki
- Połączenia wyrównawcze w łazience`,
  },
  {
    id: "instalacje-trojfazowe",
    title: "Instalacje trójfazowe 400V",
    category: "Instalacje trójfazowe",
    tags: ["trójfazowe", "400V", "silniki", "przemysł"],
    content: `**Parametry zasilania trójfazowego:**
- Napięcie fazowe: 230V
- Napięcie międzyfazowe: 400V
- Częstotliwość: 50Hz
- Relacja: U_L = U_f × √3

**Połączenie gwiazda (Y):**
- I_L = I_f
- U_L = √3 × U_f
- P = √3 × U_L × I_L × cosφ

**Połączenie trójkąt (Δ):**
- U_L = U_f
- I_L = √3 × I_f
- P = √3 × U_L × I_L × cosφ

**Zastosowania:**
- Silniki elektryczne
- Piece elektryczne
- Instalacje przemysłowe
- Stacje ładowania EV (Mode 3, 11-22 kW)
- Instalacje fotowoltaiczne > 5 kW`,
  },
  {
    id: "fotowoltaika",
    title: "Instalacje fotowoltaiczne",
    category: "Fotowoltaika",
    tags: ["fotowoltaika", "PV", "falownik", "panele", "DC", "AC"],
    content: `**Elementy instalacji PV:**
- Panele fotowoltaiczne (moduły PV)
- Falownik (string/mikroinwerter/hybrydowy)
- Zabezpieczenia DC (rozłącznik, warystor, bezpiecznik)
- Zabezpieczenia AC (wyłącznik nadprądowy, RCD typ A/B)
- Licznik dwukierunkowy
- Opcjonalnie: magazyn energii (bateryjny)

**Wymagania normatywne:**
- PN-EN 62446 – Sprawdzanie instalacji PV
- PN-HD 60364-7-712 – Instalacje PV
- Rozłącznik DC po stronie prądu stałego
- Ochrona odgromowa i przepięciowa (SPD typ 2)

**Typowe parametry:**
- Napięcie obwodu otwartego (Uoc): 30-50V/panel
- Prąd zwarciowy (Isc): 9-12A
- Moc panelu: 400-600 Wp
- Sprawność paneli: 20-23%
- Sprawność falownika: 96-98.5%

**Dobór instalacji:**
- 1 kWp wymaga ok. 4-5 m² powierzchni dachu
- Roczna produkcja w Polsce: ~950-1100 kWh/kWp
- Optymalny kąt nachylenia: 30-35°, azymut: południe`,
  },
  {
    id: "pomiary-elektryczne",
    title: "Pomiary elektryczne – metodyka i wymagania",
    category: "Pomiary elektryczne",
    tags: ["pomiary", "rezystancja izolacji", "impedancja pętli", "RCD", "uziemienie"],
    content: `**Pomiary obowiązkowe (PN-HD 60364-6):**

1. **Ciągłość przewodów ochronnych i wyrównawczych**
   - Metoda: pomiar niskim napięciem (4-24V DC, min 200mA)
   - Kryterium: R < 1Ω dla instalacji

2. **Rezystancja izolacji**
   - 230/400V SELV/PELV: pomiar 250V DC, min 0.5MΩ
   - 230/400V: pomiar 500V DC, min 1.0MΩ
   - >500V: pomiar 1000V DC, min 1.0MΩ

3. **Ochrona przez SELV i PELV**
   - Separacja od innych obwodów
   - Rezystancja izolacji jak wyżej

4. **Impedancja pętli zwarcia**
   - Zs × Ia ≤ Uo
   - Dla B16A, 230V: Zs max = 230/80 = 2.875Ω

5. **Sprawdzenie RCD**
   - Czas wyłączenia przy IΔn: ≤ 300ms (ogólne), ≤ 40ms (selektywne S)
   - Czas wyłączenia przy 5×IΔn: ≤ 40ms

6. **Rezystancja uziemienia**
   - Metoda techniczna lub cęgowa
   - Kryterium zależy od warunków`,
  },
  {
    id: "magazyny-energii",
    title: "Magazyny energii – podstawy",
    category: "Magazyny energii",
    tags: ["magazyn energii", "bateria", "ESS", "litowo-jonowe"],
    content: `**Typy magazynów energii:**
- Li-ion (NMC, LFP) – najpopularniejsze
- Ołowiowo-kwasowe (AGM, żelowe) – starsze technologie
- Przepływowe (wanadowe) – instalacje przemysłowe

**Parametry bateryjnych magazynów energii:**
- Pojemność nominalna [kWh]
- Moc ciągła/szczytowa [kW]
- Głębokość rozładowania (DoD): 80-100%
- Sprawność cyklu: 90-97%
- Żywotność: 4000-10000 cykli (LFP)
- Napięcie DC: 48V (niskie), 200-500V (wysokie)

**Zastosowania:**
- Autokonsumpcja energii z PV
- Magazynowanie energii w tarifie nocnej
- Zasilanie awaryjne (UPS)
- Stabilizacja sieci (peak shaving)

**Zabezpieczenia:**
- Rozłącznik DC
- Bezpieczniki DC
- BMS (Battery Management System)
- Ochrona przeciwpożarowa`,
  },
  {
    id: "stacje-ladowania-ev",
    title: "Stacje ładowania pojazdów elektrycznych",
    category: "Stacje ładowania samochodów elektrycznych",
    tags: ["EV", "stacja ładowania", "EVSE", "Mode 3", "wallbox"],
    content: `**Tryby ładowania (IEC 61851):**

**Mode 1** – Ładowanie z gniazda domowego
- Max 16A, 230V (3.7 kW)
- Bez komunikacji z pojazdem
- Wymaga RCD 30mA typ A

**Mode 2** – Ładowanie z kablem ICCB
- Max 32A, 230V (7.4 kW) lub 3×32A (22 kW)
- Komunikacja pilot/proximity
- Wbudowany RCD w kablu

**Mode 3** – Wallbox/stacja AC
- Max 32A, 3×400V (22 kW)
- Komunikacja PWM
- Gniazdo Type 2
- Wymagania: RCD typ B (lub A + 6mA DC), MCB, SPD typ 2

**Mode 4** – Ładowanie DC (szybkie)
- 50-350 kW (CCS/CHAdeMO)
- Komunikacja cyfrowa (PLC)
- Wbudowane zabezpieczenia w stacji

**Dobór zabezpieczeń dla wallbox 11kW:**
- MCB: C20A 3P
- RCD: typ A 30mA (+ detekcja DC 6mA) lub typ B
- Przewód: 5×4mm² Cu (do 25m)
- SPD: typ 2`,
  },
  {
    id: "automatyka-przemyslowa",
    title: "Automatyka przemysłowa – podstawy",
    category: "Automatyka przemysłowa",
    tags: ["PLC", "stycznik", "przekaźnik", "automatyka", "sterowanie"],
    content: `**Elementy automatyki:**

**Styczniki:**
- AC-1: obciążenia rezystancyjne
- AC-2: rozruch silników pierścieniowych
- AC-3: rozruch silników klatkowych
- AC-4: hamowanie przeciwprądowe

**Przekaźniki:**
- Elektromechaniczne
- Półprzewodnikowe (SSR)
- Czasowe (opóźnienie załączenia/wyłączenia)
- Termiczne (ochrona silników)

**PLC (Programmable Logic Controller):**
- Wejścia cyfrowe (DI): 24V DC
- Wyjścia cyfrowe (DO): przekaźnikowe/tranzystorowe
- Wejścia analogowe (AI): 0-10V, 4-20mA
- Wyjścia analogowe (AO): 0-10V, 4-20mA
- Komunikacja: Modbus, Profibus, Profinet, EtherNet/IP

**Rozruch silnika gwiazda-trójkąt:**
1. Załączenie w gwiazdę (Y): prąd rozruchu 1/3
2. Po 5-10s przełączenie na trójkąt (Δ)
3. Prąd rozruchu: ~2× In (zamiast ~6× In przy bezpośrednim)`,
  },
  {
    id: "uziemienia",
    title: "Uziemienia i połączenia wyrównawcze",
    category: "Uziemienia",
    tags: ["uziemienie", "uziom", "połączenia wyrównawcze", "GSP"],
    content: `**Rodzaje uziomów:**
- Fundamentowy (w fundamencie budynku) – preferowany
- Otokowy (wokół budynku)
- Pionowy (pręty, profile)
- Promieniowy (taśmy, pręty poziome)

**Materiały uziomów:**
- Stal ocynkowana: bednarka 30×4mm, pręt Ø12mm
- Miedź: linka 50mm², pręt Ø15mm
- Stal nierdzewna

**Połączenia wyrównawcze:**
- Główna szyna wyrównawcza (GSP) – obowiązkowa
- Połączenia wyrównawcze główne: rury wodne, gazowe, c.o., metalowe konstrukcje
- Połączenia wyrównawcze dodatkowe: w łazienkach, basenach

**Przewody wyrównawcze:**
- Główne: min 6mm² Cu / 16mm² Al / 50mm² Fe
- Dodatkowe: min 2.5mm² Cu (z ochroną mech.) lub 4mm² Cu

**Pomiar rezystancji uziemienia:**
- Metoda techniczna (3-biegunowa)
- Metoda cęgowa (bezinwazyjna)
- Kryterium: zależy od typu instalacji i ochrony`,
  },
];

export const knowledgeCategories = [
  "Normy elektryczne",
  "Podstawy elektryki",
  "Instalacje jednofazowe",
  "Instalacje trójfazowe",
  "Ochrona przeciwporażeniowa",
  "Uziemienia",
  "Pomiary elektryczne",
  "Fotowoltaika",
  "Magazyny energii",
  "Stacje ładowania samochodów elektrycznych",
  "Automatyka przemysłowa",
];
