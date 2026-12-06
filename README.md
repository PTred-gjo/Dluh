# Dluh

Jednoúčelová Android aplikace: ukazuje tvůj dluh velkými červenými číslicemi
(`−12 345 Kč`) na ploše a v notifikaci, která nejde zahodit.

## Funkce

- **Okénko pro dluh** – po otevření rovnou píšeš číslo, `Uložit` / Enter.
- **Widget na plochu** – velké červené číslo, roztažitelný na libovolnou velikost
  (text se automaticky zvětší). Tlačítko *Přidat widget na plochu* ho vloží rovnou.
- **Trvalá notifikace** – foreground služba + `deleteIntent`: když notifikaci smažeš
  (swipe / Vymazat vše), okamžitě se vrátí. Kanál je tichý (bez zvuku, bez vibrací,
  bez vyskakování) → nespamuje. Po restartu telefonu se obnoví sama.

## Doplněno navíc (dle „domysli zbytek“)

- Rychlá úprava o částku: `− Splatit` / `+ Přidat` (přeplatek = dluh 0).
- Nastavení: popisek, měna (i prázdná), barva čísla (hex), notifikace on/off,
  popisek ve widgetu on/off, tmavé/průhledné pozadí widgetu.
- Tlačítka: vypnout optimalizaci baterie, otevřít nastavení notifikací.
- Živý náhled čísla při psaní.

## Build

Push na `main` → GitHub Actions sestaví `Dluh.apk` a přidá ho do **Releases**
(stáhneš přímo z mobilu). Všechny buildy jsou podepsané stejným klíčem
(`app/dluh.keystore`), takže nová verze se nainstaluje přes starou a data zůstanou.

Lokálně: `./gradlew assembleRelease` (potřeba Android SDK, JDK 17).

## Omezení Androidu

- *Vynutit ukončení* v nastavení aplikace nebo tlačítko *Zastavit* ve správci aktivních
  aplikací (Android 13+) službu zabije – vrátí se až po otevření appky / restartu.
- Některé nadstavby (Xiaomi, Huawei, Samsung) agresivně zabíjejí aplikace – vypni
  optimalizaci baterie (tlačítko v aplikaci) a případně povol *Autostart*.

Technika: čistá Java, žádné knihovny, minSdk 26 (Android 8), targetSdk 34.
