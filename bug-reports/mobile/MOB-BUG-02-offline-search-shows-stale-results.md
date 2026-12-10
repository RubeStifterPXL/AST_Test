# MOB-BUG-02 – Zoeken zonder verbinding toont geen melding, de oude resultaten blijven staan

| Veld | Waarde |
|---|---|
| Bug-ID | MOB-BUG-02 |
| User story | M13 – Als gebruiker wil ik begrijpen dat ik offline ben |
| Scherm | Catalog (`catalog-search`, `catalog-search-button`, `catalog-error`, `offline-banner`) |
| Rol | Gast (ook als student, zelfde scherm) |
| Toestel | Pixel 9 emulator (sdk_gphone64_x86_64); CI: Android-emulator `google_apis` x86_64, profiel Pixel 6, scherm 720x1600 @ 320 dpi |
| Android-versie | Android 14 (API 34) |
| App-versie | 1.0.0 (versionCode 1), `mobile-tests/apk/qacademy-team2.apk` |
| Server | Team 2 – https://qacademyb.duckdns.org |
| Ernst / prioriteit | Middel / Middel |
| Scenario | `features/network/M13_offline.feature` – "Zoeken zonder verbinding toont een melding in plaats van oude resultaten" |
| Reproduceerbaar | Ja, bij elke run (lokaal 30/11/2026 en in elke CI-run), ook bij verkennend testen |
| Status | Open |

## Precondities
Het scenario maakt zelf een gepubliceerde cursus aan (unieke titel met run-id) en zet daarna wifi én mobiele data uit (`mobile: setConnectivity`). Na het scenario wordt het netwerk altijd terug aangezet.

## Stappen om te reproduceren
1. Start de app en tik op **Browse catalog as guest**: de catalogus laadt.
2. Zet wifi en mobiele data uit. Bovenaan verschijnt "You are offline" (correct).
3. Typ een zoekterm (bv. de titel van de testcursus) en tik op **Search**.

## Verwacht resultaat
Volgens M13: "Een actie die de server nodig heeft (inloggen, laden, inschrijven, betalen, annuleren, opslaan) toont "No connection. Check your network and try again." en verandert niets." Zoeken laadt een nieuwe lijst van de server, dus de melding moet verschijnen.

## Actueel resultaat
Er verschijnt geen melding. De lijst van vóór de zoekopdracht blijft ongewijzigd staan (teller bv. "1449 courses", ook al staat er een zoekterm in het veld), zodat het lijkt alsof de zoekopdracht niets filterde.

```
org.openqa.selenium.TimeoutException: Expected condition failed:
Tekst van AppiumBy.id: catalog-error werd niet 'No connection. Check your network and try again.'
```

Ter vergelijking: een cursusdetail openen zonder verbinding toont wél de melding met Retry, en na het herstellen van de verbinding lukt Retry (scenario "Een scherm dat niets kan tonen biedt Retry" slaagt). Ook inloggen zonder verbinding toont de melding correct.

## Bewijs
- Lokale run 30/11/2026 (Pixel 9 emulator, Android 14).
- CI-runs (*Full test suite* op `main`): [run #4](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/48083859807) en [run #5](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/48103607446), workflow *Mobile tests (Appium)*.
- Screenshot + page source: artifact `mobile-failures-<run>` → `Zoeken_zonder_verbinding_toont_een_melding_in_plaats_van_oude_resultaten.png` / `.xml`.

## Impact
Een gebruiker zonder verbinding krijgt geen feedback op zijn zoekopdracht en ziet een lijst die niet overeenkomt met wat in het zoekveld staat.
