# MOB-BUG-000 – <korte, concrete titel>

| Veld | Waarde |
|---|---|
| Bug-ID | MOB-BUG-000 |
| User story | Mxx – <story> |
| Scherm | <scherm + test-id, bv. Catalog (`catalog-list`)> |
| Rol | <gast / student / instructor + account> |
| Toestel | <emulator/toestel, bv. Pixel 9 emulator (sdk_gphone64_x86_64)> |
| Android-versie | <bv. Android 14 (API 34)> |
| App-versie | <bv. 1.0.0 (versionCode 1), `qacademy-team2.apk`> |
| Server | Team 2 – https://qacademyb.duckdns.org |
| Ernst / prioriteit | Kritiek / Hoog / Middel / Laag |
| Scenario | `features/<map>/<bestand>.feature` – "<scenario>" |
| Reproduceerbaar | Ja / Soms (x van y runs) |
| Status | Open |

## Precondities
<testdata die het scenario zelf aanmaakt>

## Stappen om te reproduceren
1. ...

## Verwacht resultaat
<met verwijzing naar de acceptatiecriteria van de user story>

## Actueel resultaat
<wat gebeurt er; plak de foutmelding uit het Cucumber-rapport>

## Bewijs
- CI-run: workflow *Mobile tests (Appium)*, run #..
- Screenshot + page source: artifact `mobile-failures-<run>` → `<scenario>.png` / `.xml`
- Cucumber-rapport: artifact `mobile-report-<run>` → `cucumber.html`

## Impact
<gevolg voor de gebruiker>
