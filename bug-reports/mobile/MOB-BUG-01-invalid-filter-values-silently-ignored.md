# MOB-BUG-01 – Ongeldige filterwaarden worden stil genegeerd in plaats van de fout van de server te tonen

| Veld | Waarde |
|---|---|
| Bug-ID | MOB-BUG-01 |
| User story | M10 – Als gebruiker wil ik filteren |
| Scherm | Catalog, filters (`filter-age`, `filter-max-price`, `filter-apply`, `catalog-error`) |
| Rol | Gast (ook als student, zelfde scherm) |
| Toestel | Pixel 9 emulator (sdk_gphone64_x86_64); CI: Android-emulator `google_apis` x86_64, profiel Pixel 6, scherm 720x1600 @ 320 dpi |
| Android-versie | Android 14 (API 34) |
| App-versie | 1.0.0 (versionCode 1), `mobile-tests/apk/qacademy-team2.apk` |
| Server | Team 2 – https://qacademyb.duckdns.org |
| Ernst / prioriteit | Middel / Middel |
| Scenario | `features/catalog/M10_filteren.feature` – "Ongeldige waarde toont de foutmelding van de server en de app crasht niet" (5 voorbeelden) |
| Reproduceerbaar | Ja, bij elke run (lokaal 30/11/2026 en in elke CI-run) |
| Status | Open |

## Precondities
Geen testdata nodig: de catalogus als gast openen volstaat.

## Stappen om te reproduceren
1. Start de app en tik op **Browse catalog as guest**.
2. Tik op **Filters**.
3. Vul bij **Age** `121` in (of `-1`, of `12.5`), of bij **Max price (EUR)** `-5` (of `abc`).
4. Tik op **Apply**.

## Verwacht resultaat
Volgens M10: "Geldig zijn een maximumprijs vanaf 0 en een leeftijd van 0 t/m 120; bij een andere of niet-numerieke waarde toont de app de foutmelding van de server (bv. "age must be between 0 and 120") en crasht niet."

De server geeft die meldingen wel (gecontroleerd met `GET /api/public/courses`):

| Waarde | Antwoord van de API |
|---|---|
| `age=121`, `age=-1` | 400 "age must be between 0 and 120" |
| `age=12.5` | 400 "age must be a number" |
| `maxPrice=-5` | 400 "maxPrice must be >= 0" |
| `maxPrice=abc` | 400 "maxPrice must be a number" |

## Actueel resultaat
Geen foutmelding (`catalog-error` verschijnt niet). De ongeldige waarde blijft in het veld staan, maar de lijst blijft ongefilterd: de teller toont nog steeds het totaal (bv. "1501 courses"). De gebruiker denkt dat de filter toegepast is.

```
org.openqa.selenium.TimeoutException: Expected condition failed:
Tekst van AppiumBy.id: catalog-error werd niet 'age must be between 0 and 120'
```

Opvallend: in een verkennende test verscheen de melding "age must be between 0 and 120" wél, toen de lijst vlak daarvoor leeg was door een zoekterm zonder resultaat. De fout wordt dus enkel getoond als er geen resultaten op het scherm staan.

Geldige grenswaarden (Age `0` en `120`, Max price `0`) werken correct (scenario "Grenswaarden die wel geldig zijn geven geen fout" slaagt).

## Bewijs
- Lokale run 30/11/2026 (Pixel 9 emulator, Android 14): 5 van de 5 voorbeelden falen op dezelfde stap.
- CI-runs (*Full test suite* op `main`): [run #4](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/48083859807) en [run #5](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/48103607446), workflow *Mobile tests (Appium)*.
- Screenshot + page source: artifact `mobile-failures-<run>` → `Ongeldige_waarde_toont_de_foutmelding_van_de_server_en_de_app_crasht_niet_Age_121_.png` / `.xml`.

## Impact
Een gebruiker die een tikfout maakt (bv. een negatieve prijs of een leeftijd met komma) krijgt de volledige catalogus te zien en denkt dat er gefilterd is. Geen crash, maar misleidende resultaten.
