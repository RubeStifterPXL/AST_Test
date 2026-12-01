# QAcademy Test Automation Suite - team 2

[![API tests](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/workflows/api-tests.yml/badge.svg)](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/workflows/api-tests.yml)
[![Web tests](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/workflows/web-tests.yml/badge.svg)](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/workflows/web-tests.yml)
[![Mobile tests](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/workflows/mobile-tests.yml/badge.svg)](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/workflows/mobile-tests.yml)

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
│   └── mobile-tests.yml          Appium + emulator, PR op mobile-tests/** + manueel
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

## CI (GitHub Actions)

| | API tests | Web tests | Mobile tests |
|---|---|---|---|
| Triggers | push op `main` en PR die `api-tests/**` wijzigt, *Run workflow* | push op `main` en PR die `web-tests/**` wijzigt, *Run workflow* (browser + server kiezen; `all` = Chromium, Firefox en WebKit) | PR die `mobile-tests/**` wijzigt, *Run workflow* (Cucumber-tags + server kiezen). Geen push-trigger: een emulatorrun kost ±25 min |
| Omgeving | Node 20 | JDK 21, Playwright-browsers | Android 14-emulator (API 34, Pixel 6, KVM) + Appium 3 op de runner |
| Parallel | 1 job | browser-matrix (Chromium, Firefox, WebKit) x 3 shards per JUnit-tag | 1 job (één emulator; scenario's na elkaar) |
| Retries | - | max 1 (`-Dretries=1`); een test die pas na een retry slaagt staat als **flaky** in de samenvatting | - |
| Faalt bij | falende assertie | falende test (`mvn` exit code) | falend scenario (`mvn` exit code) |
| Rapport (altijd) | `newman-report-<nr>`: HTML, JUnit, JSON | `web-report-<browser>-<shard>-<nr>`: HTML (surefire), JUnit-XML; `web-traces-...`: Playwright-traces + screenshots van gefaalde tests | `mobile-report-<nr>`: Cucumber HTML/JSON, JUnit-XML, Appium-log; `mobile-failures-<nr>`: screenshot + page source per gefaald scenario |
| Samenvatting | tabel per run in de job summary | tabel per job: totalen, gefaalde tests, flaky tests | tabel per run: totalen, per user story, gefaalde scenario's met stap en fout |

De drie workflows delen de concurrency-groep `qacademy-environment`: ze draaien nooit tegelijk tegen dezelfde omgeving (de API-suite reset aan het einde de testdata van het team; de web- en mobiele tests maken hun eigen cursussen en ruimen ze op).

### Geheimen en variabelen

Geen wachtwoorden, tokens of IP's in de repository. Instellen in *Settings → Secrets and variables → Actions*:

| Naam | Soort | Verplicht | Waarde |
|---|---|---|---|
| `QA_PASSWORD` | secret | ja | wachtwoord van de testgebruikers |
| `QA_BASE_URL` | variable | nee | standaard `https://qacademyb.duckdns.org` |
| `QA_KEYCLOAK_URL` | variable | nee | standaard `https://qacademy-auth.duckdns.org` |
| `MOBILE_TAGS` | variable | nee | beperkt een PR-run van de mobiele suite, bv. `@M10 or @M27` (standaard: alles behalve `@wip`) |

`.gitignore` sluit `target/`, `node_modules/`, rapporten, traces, screenshots, `.auth/` en `.env` uit.

## Werkwijze

- Werk op een feature-branch en open een pull request naar `main`; merge enkel met groene pipeline (of met rode tests die enkel gedocumenteerde SUT-bugs zijn).
  Aanbevolen: *Settings → Branches → Add rule* op `main` met "Require a pull request" en "Require status checks to pass".
- Elke testklasse draagt `@Author`, elk mobiel feature-bestand een tag `@author_<naam>`; commit je eigen tests vanuit je eigen GitHub-account.
- Nieuwe bug: kopieer het sjabloon in `bug-reports/api/`, `bug-reports/web/` of `bug-reports/mobile/` en voeg een rij toe in `bug-reports/README.md`.
