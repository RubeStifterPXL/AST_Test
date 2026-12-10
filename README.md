# QAcademy Test Automation Suite - team 2

[![API tests](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/workflows/api-tests.yml/badge.svg)](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/workflows/api-tests.yml)
[![Web tests](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/workflows/web-tests.yml/badge.svg)](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/workflows/web-tests.yml)
[![Mobile tests](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/workflows/mobile-tests.yml/badge.svg)](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/workflows/mobile-tests.yml)
[![Full test suite](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/workflows/full-suite.yml/badge.svg)](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/workflows/full-suite.yml)

Volledige testautomatisatie (TAS) voor **QAcademy**, het cursusplatform van team 2 (`https://qacademyb.duckdns.org`):
Angular-frontend, Android-app (Jetpack Compose), Spring Boot REST API, PostgreSQL en Keycloak.
Team: Gijs Colson, Flor Martens, Rube Stifter.

> Een rode badge betekent hier niet "kapotte tests": elke rode test wijst op een gedocumenteerde bug in de SUT (zie [bug-reports/](bug-reports/)).

## Inhoud

```
.
├── README.md                     dit overzicht
├── .github/workflows/
│   ├── api-tests.yml             Newman, push op main/PR op api-tests/** + manueel
│   ├── web-tests.yml             Playwright, push op main/PR op web-tests/** + manueel
│   ├── mobile-tests.yml          Appium + emulator, PR op mobile-tests/** + manueel
│   └── full-suite.yml            API -> web -> mobiel in één run + gecombineerd Allure-rapport
├── .github/scripts/              redact_secrets.py (geheimen uit rapporten), allure_bugs.py (bugkoppeling)
├── api-tests/                    PE1: Postman-collectie, testplan, logboek (Node/Newman)   -> api-tests/README.md
├── web-tests/                    PE2: Playwright for Java (Maven)                          -> web-tests/README.md
├── mobile-tests/                 PE3: Appium + Cucumber (Maven), APK in apk/               -> mobile-tests/README.md
└── bug-reports/                  één bestand per bug, API, web en mobiel                   -> bug-reports/README.md
```

`api-tests/`, `web-tests/` en `mobile-tests/` zijn onafhankelijke projecten (eigen build-bestand, eigen afhankelijkheden, eigen pipeline). Een trage browser- of emulatortest blokkeert de API-tests niet.

## Lokaal draaien

| Suite | Vereisten | Commando |
|---|---|---|
| API | Node 20 | `cd api-tests && npm ci && QA_PASSWORD=... npm test` |
| Web | JDK 21+ (Maven niet nodig: Maven Wrapper) | `cd web-tests && cp .env.example .env` (QA_PASSWORD invullen), `./mvnw exec:java@install-browsers`, `./mvnw test` (Windows: `mvnw ...`) |
| Mobiel | JDK 21+, Node 20+, Android SDK met emulator (AVD), Appium 3 + UiAutomator2-driver | emulator en `appium` starten, dan `cd mobile-tests && cp .env.example .env` (QA_PASSWORD invullen), `./mvnw test` of één story: `./mvnw test -Dtags=@M13`. Details: [mobile-tests/README.md](mobile-tests/README.md) |

## Uitvoering: welke tests draaien wanneer?

| Wanneer | Wat | Duur (±) | Waarom |
|---|---|---|---|
| Elke PR en elke push op `main` die een testmap wijzigt | **smoke** van die laag: API (setup, cursusdetail, rollen, inschrijven + betalen, opruimen), web (7 tests met `@Tag("smoke")`, Chromium), mobiel (6 scenario's met `@smoke`, emulator) | 1 / 4 / 15 min | snelle feedback op het kritieke pad; bewust zonder tests met gekende bugs, dus een rode smoke = iets nieuws |
| Manueel per laag (*Actions → API/Web/Mobile tests → Run workflow*) | standaard de **volledige** suite van die laag (keuze smoke/full, server, browsers, tags) | 2 / 15 / 30 min | een laag grondig testen na een wijziging |
| Manueel: *Actions → Full test suite → Run workflow* | **API → web → mobiel** na elkaar, daarna één gecombineerd Allure-rapport | ±50 min | vóór een release of demo; dit zijn de runs voor de eindrapportering |

Smoke lokaal: `SUITE=smoke npm test` (API), `./mvnw test -Dgroups=smoke` (web), `./mvnw test -Dtags=@smoke` (mobiel).

## Rapporten en resultaten

- Elke run maakt een **Allure-rapport** als één HTML-bestand (artifact `allure-report-...`, downloaden en openen in de browser, geen server nodig). *Full test suite* maakt er één over de drie lagen: `allure-report-full-suite-<nr>`.
- Elke rode test die een gekende bug aantoont, linkt naar zijn bugrapport in [`bug-reports/`](bug-reports/) (`@Issue("WEB-BUG-01")`, tag `@issue=MOB-BUG-01`, `// @allure.link.issue=BUG-01` in Postman). De foutmelding begint dan met `[ID] titel van de bug`, en Allure deelt elke rode test in bij **Gekende bug in de app** of **Onverwacht rood** (tabblad *Categories*). Zo is elke fout te begrijpen zonder de code te openen.
- De job summary van *Full test suite* toont per laag de totalen en elke rode test met zijn oorzaak.
- **Geen wachtwoorden of tokens in de artifacts**: GitHub maskeert secrets enkel in de logs. Vóór het publiceren haalt `.github/scripts/redact_secrets.py` het wachtwoord (ook gecodeerd) en elke JWT uit alle rapporten, en de webtests nemen in CI geen Playwright-traces op (die bevatten ingetypte wachtwoorden). Bij falen blijven screenshots bewaard.

### Runs voor de eindrapportering

| Run | Datum | Resultaat | Rapport |
|---|---|---|---|
| [#4](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/48083859807) (officieel 1) | 08/12/2026, `main` | API 129 tests: 8 rood, allemaal gekende bugs (BUG-01..04, PERF-01). Web 165 tests: 5 rood (WEB-BUG-01..04). Mobiel 60 scenario's: 7 rood (MOB-BUG-01..03) + 1 onverwacht: M13 "Inloggen zonder verbinding", testtiming op een trage runner, zie hieronder | `allure-report-full-suite-4` |
| [#5](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/48103607446) (officieel 2) | 08/12/2026, `main` | API 129 tests: 8 rood, allemaal gekende bugs. Web 165 tests: 5 rood, dezelfde 5 als in #4 (WEB-BUG-01..04); het gecombineerde rapport toont er 1 als onverwacht, zie hieronder. Mobiel 60 scenario's: 7 rood (MOB-BUG-01..03), alle gekoppeld; M13 is weer groen | `allure-report-full-suite-5` |

Voorafgaande run: [#3](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/48070256982) (08/12/2026). Zelfde 20 gekende bugs, maar het gecombineerde rapport toonde de 7 mobiele als "Rood: onverwacht" zonder link naar het bugrapport. Oorzaak: de mobiele controles gooiden een `TimeoutException` (Allure: *broken*), en `allure_bugs.py` koppelt bewust enkel *failed* aan een bugrapport. Opgelost in PR #12 (controles in Dan-stappen falen nu als `AssertionError`). Daarom telt #3 niet als officiële run.

**M13 in run #4:** na het terug online gaan bleef het menu langer dan 20 s weg. Waarschijnlijke oorzaak: de stap "ik opnieuw op Log in tik" stopte zodra er even geen "No connection"-melding stond, ook als die poging daarna alsnog mislukte. Op de tragere runner viel dat op. Geen app-bug: in run #3 en alle eerdere runs was dit scenario groen. Opgelost in PR #13 (opnieuw tikken tot het menu zichtbaar is, max. 60 s).

**Web in run #5:** `CatalogBrowseTest.draftCourseIsNotListed` faalde zoals verwacht op WEB-BUG-01 (JUnit: "Locator expected to have count: 0"). De retry liep daarna vast in een time-out van 15 s, en Allure toont die laatste poging. Daarom staat de test in het gecombineerde rapport als "onverwacht" en niet als gekende bug. Het gaat om dezelfde bug als in run #4: zie de job summary van `catalog-auth-admin`.

## CI (GitHub Actions)

| | API tests | Web tests | Mobile tests |
|---|---|---|---|
| Triggers | push op `main` en PR die `api-tests/**` wijzigt (smoke), *Run workflow* (standaard full) | push op `main` en PR die `web-tests/**` wijzigt (smoke), *Run workflow* (standaard full; browser + server kiezen; `all` = Chromium, Firefox en WebKit) | PR die `mobile-tests/**` wijzigt (smoke), *Run workflow* (standaard full; of eigen Cucumber-tags). Geen push-trigger: een emulatorrun kost ±15-30 min |
| Omgeving | Node 20 | JDK 21, Playwright-browsers | Android 14-emulator (API 34, Pixel 6, KVM) + Appium 3 op de runner |
| Parallel | 1 job | full: browser-matrix x 3 shards per JUnit-tag; smoke: 1 job | 1 job (één emulator; scenario's na elkaar) |
| Retries | - | max 1 (`-Dretries=1`); een test die pas na een retry slaagt staat als **flaky** in de samenvatting | - |
| Faalt bij | falende assertie | falende test (`mvn` exit code) | falend scenario (`mvn` exit code) |
| Allure-rapport (altijd) | `allure-report-api-<nr>` | `allure-report-web-<nr>` (alle browsers en shards samen) | `allure-report-mobile-<nr>` |
| Ruwe rapporten (altijd) | `newman-report-<nr>`: HTML, JUnit, JSON | `web-report-<browser>-<shard>-<nr>`: HTML (surefire), JUnit-XML; `web-screenshots-...`: screenshots van gefaalde tests | `mobile-report-<nr>`: Cucumber HTML/JSON, JUnit-XML, Appium-log; `mobile-failures-<nr>`: screenshot + page source per gefaald scenario |
| Samenvatting | tabel per run in de job summary | tabel per job: totalen, gefaalde tests, flaky tests | tabel per run: totalen, per user story, gefaalde scenario's met stap en fout |

De drie workflows delen de concurrency-groep `qacademy-environment`: ze draaien nooit tegelijk tegen dezelfde omgeving (de API-suite reset aan het einde de testdata van het team; de web- en mobiele tests maken hun eigen cursussen en ruimen ze op). Kanttekening: GitHub houdt per groep maar één run in de wachtrij; starten er drie tegelijk (een PR die alle drie de mappen wijzigt), dan wordt de middelste geannuleerd. Start ze dan opnieuw, of gebruik *Full test suite*, die ze na elkaar draait.

### Geheimen en variabelen

Geen wachtwoorden, tokens of IP's in de repository. Instellen in *Settings → Secrets and variables → Actions*:

| Naam | Soort | Verplicht | Waarde |
|---|---|---|---|
| `QA_PASSWORD` | secret | ja | wachtwoord van de testgebruikers |
| `QA_BASE_URL` | variable | nee | standaard `https://qacademyb.duckdns.org` |
| `QA_KEYCLOAK_URL` | variable | nee | standaard `https://qacademy-auth.duckdns.org` |

`.gitignore` sluit `target/`, `node_modules/`, rapporten, traces, screenshots, `.auth/` en `.env` uit.

## Werkwijze

- Werk op een feature-branch en open een pull request naar `main`; merge enkel met groene pipeline (of met rode tests die enkel gedocumenteerde SUT-bugs zijn).
  Aanbevolen: *Settings → Branches → Add rule* op `main` met "Require a pull request" en "Require status checks to pass".
- Elke testklasse draagt `@Author`, elk mobiel feature-bestand een tag `@author_<naam>`; commit je eigen tests vanuit je eigen GitHub-account.
- Nieuwe bug: kopieer het sjabloon in `bug-reports/api/`, `bug-reports/web/` of `bug-reports/mobile/` en voeg een rij toe in `bug-reports/README.md`.
