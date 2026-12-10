# QAcademy mobile tests (Appium + Cucumber)

End-to-end tests voor de Android-app van QAcademy (team 2), via de app op een emulator, tegen de
echte backend, database en Keycloak (geen mocks).
Java 21, Appium Java client 10 (UiAutomator2), Cucumber 7 op het JUnit Platform, AssertJ, PDFBox
(certificaat-PDF lezen), Jackson (API-setup).

## Snel starten (lokaal)

Vereist: **JDK 21+**, **Node 20+**, de **Android SDK** (Android Studio) met een emulator (AVD) en
**Appium 3** met de UiAutomator2-driver. Maven installeren hoeft niet (Maven Wrapper).

```bash
npm install -g appium                       # eenmalig
appium driver install uiautomator2          # eenmalig
emulator -avd Pixel_9_API_34                # of start de AVD vanuit Android Studio
appium --address 127.0.0.1 --port 4723      # in een tweede venster
cd mobile-tests
cp .env.example .env                        # Windows: copy .env.example .env ; vul QA_PASSWORD in
./mvnw test                                 # volledige suite (Windows: mvnw test)
```

De APK (`apk/qacademy-team2.apk`) wordt bij de start van de sessie automatisch geïnstalleerd.

| Wat | Commando |
|---|---|
| Eén user story | `./mvnw test -Dtags=@M13` |
| Meerdere | `./mvnw test "-Dtags=@M15 or @M16"` |
| Een categorie | `./mvnw test -Dtags=@network` · `@gesture` · `@student` · `@instructor` · `@e2e` |
| Werk van één auteur | `./mvnw test -Dtags=@author_Gijs_Colson` |
| Rapport | `target/reports/cucumber.html` (ook `cucumber.json`, `cucumber.xml`) |
| Screenshot + page source van gefaalde scenario's | `target/artifacts/` |

## Configuratie

Alles via omgevingsvariabelen (CI: GitHub secrets/variables) of `mobile-tests/.env` lokaal
(staat in `.gitignore`); dezelfde code draait lokaal en in CI.

| Variabele | Standaard | Doel |
|---|---|---|
| `QA_PASSWORD` | **verplicht**, geen standaard | wachtwoord van de testgebruikers (ook van de accounts die de suite per run aanmaakt) |
| `BASE_URL` / `KEYCLOAK_URL` | team 2 | API en Keycloak voor de setup |
| `APPIUM_URL` | `http://127.0.0.1:4723` | Appium-server |
| `DEVICE_UDID` | leeg | ander toestel dan het enige dat adb ziet |
| `APK_PATH` | `apk/qacademy-team2.apk` | te installeren app |
| `TIMEOUT_SECONDS` | `20` | expliciete waits |

## Structuur en design patterns

```
src/test/java/be/pxl/qacademy/mobile/
├── RunCucumberTest.java   start Cucumber via het JUnit Platform (rapporten in target/reports)
├── config/                Config (env/.env), TestUser (vaste accounts), Account
├── api/                   ApiClient (Keycloak-token per account), QAcademyApi (setup/opruimen via REST)
├── factories/             CourseBuilder (Builder), RunAccounts (accounts per run), TestCourse, TestDataTracker, RunId
├── screens/               Page Objects: één klasse per scherm + NavBar (geen locators buiten deze map)
├── steps/                 Gherkin-stappen per domein (Login, Session, Catalog, Detail, Network, Student, Instructor)
│                          en per story van Gijs (CatalogBrowse M8, CatalogSearch M9, CatalogFilter M10, CourseDetailInfo M11, MySubscriptions M19)
└── support/               DriverManager (sessie + bekende begintoestand), Hooks, Waits, Gestures, Device, TestContext
src/test/resources/features/   auth/, catalog/, network/, student/, instructor/, e2e/
```

- **Page Object Model**: elke `screens/`-klasse kent de test-id's van één scherm; steps kennen geen locators.
- **Builder / Factory**: `CourseBuilder` maakt een eigen cursus via de API (titel en slug met run-id,
  modules, locatie, datums, instructor, publiceren) en registreert ze voor opruiming. `RunAccounts`
  maakt per run eigen studenten en instructors aan.
- **Herbruikbare Gherkin-stappen**: bv. `Gegeven ik ben ingelogd als "student 2"`,
  `Als ik het detail van "de betaalde cursus" open`, `Dan staat "..." onder My courses met status "Confirmed"`.
- **Driver-fixture met bekende begintoestand**: één Appium-sessie per run; vóór elk scenario wordt de app
  gestopt, worden haar gegevens gewist (`mobile: clearApp`: uitgelogd, geen cache, geen bestanden) en
  start ze opnieuw op het loginscherm. Netwerk aan, scherm staand.
- **Eigen helpers**: `Waits` (expliciete waits, nooit `Thread.sleep`), `Gestures` (scrollen tot een element,
  pull-to-refresh), `Device` (netwerk, rotatie, deep link, bestand van het toestel halen).
- **Bij falen**: automatisch een screenshot én de page source, in het Cucumber-rapport en in `target/artifacts/`.

## Testdata: onafhankelijk en herhaalbaar

- Elke test maakt **zijn eigen cursussen** (titel `QA <run-id> <label> <uniek>`); zoekopdrachten gebruiken die
  unieke tekst, zodat data van teamgenoten of andere pipelines niets beïnvloedt.
- **Eigen accounts per run** (`qa-stu1-<run-id>`, `qa-ins1-<run-id>`, ...). De vaste accounts hebben honderden
  inschrijvingen en cursussen van eerdere runs (instructor.test: 1364 cursussen): een eigen item terugvinden of
  een lege toestand testen is daar onmogelijk. De accounts worden na de run uitgeschakeld (de API kent geen delete).
- Na elk scenario ruimt `TestDataTracker` op: cursus verwijderen, of annuleren als ze inschrijvingen had.
- **Nooit** *Reset test data*: dat wist de inschrijvingen van het hele team.

## User stories en scenario's

Elke feature heeft een tag per story (`@M15`), per domein en per auteur (`@author_<naam>`).

| Story | Feature | Scenario's | Auteur |
|---|---|---|---|
| M1 Inloggen (rol bepaalt startscherm en menu) | `auth/M01_inloggen.feature` | 3 | Rube Stifter |
| M2 Duidelijke fout bij ongeldige gegevens | `auth/M02_ongeldige_login.feature` | 5 | Rube Stifter |
| M3 Wachtwoord tijdelijk tonen | `auth/M03_wachtwoord_tonen.feature` | 2 | Rube Stifter |
| M5 Catalogus als gast | `catalog/M05_gast_catalogus.feature` | 3 | Rube Stifter |
| M13 Offline (**netwerktest**) | `network/M13_offline.feature` | 4 | Rube Stifter |
| M8 Bladeren (**gebaar: scrollen**) | `catalog/M08_bladeren.feature` | 2 | Gijs Colson |
| M9 Zoeken | `catalog/M09_zoeken.feature` | 4 | Gijs Colson |
| M10 Filteren (incl. grenswaarden) | `catalog/M10_filteren.feature` | 16 | Gijs Colson |
| M11 Cursusdetail | `catalog/M11_cursusdetail.feature` | 2 | Gijs Colson |
| M19 Mijn inschrijvingen (**gebaar: pull-to-refresh**) | `student/M19_mijn_inschrijvingen.feature` | 4 | Gijs Colson |
| M15 Inschrijven gratis cursus | `student/M15_inschrijven_gratis.feature` | 1 | Flor Martens |
| M16 Inschrijven en betalen | `student/M16_inschrijven_betalen.feature` | 3 | Flor Martens |
| M17 Volle cursus (HARD_CAP, WAITLIST, doorschuiven) | `student/M17_volle_cursus.feature` | 5 | Flor Martens |
| M25 Instructor: enkel eigen cursussen | `instructor/M25_eigen_cursussen.feature` | 2 | Flor Martens |
| M27 Instructor: aanwezigheid registreren | `instructor/M27_aanwezigheid.feature` | 2 | Flor Martens |
| E2E Levenscyclus (M15, M17, M21, M22, M27, M28) | `e2e/E2E_cursus_levenscyclus.feature` | 1 | Team |

### Mobiele testaspecten

- **Netwerk (M13)**: wifi én mobiele data uit via `mobile: setConnectivity`. Getest: offline-balk verschijnt en
  verdwijnt, duidelijke melding met Retry op een scherm dat niets kan tonen, opnieuw proberen na herstel lukt,
  inloggen offline. Het netwerk gaat **altijd** terug aan in een `@After`-hook (ook als het scenario faalt).
- **Gebaren**: scrollen tot een element buiten beeld (M8: Load more onderaan, een cursus op de derde pagina openen)
  en pull-to-refresh met echte verversing (M19: eerst via de API een inschrijving maken of annuleren, dan slepen
  en controleren dat de wijziging verschijnt).

## Verwachte rode scenario's (bugs)

Een scenario faalt alleen door een bug in de app of de backend. Elk rood scenario heeft een bugrapport in
[`../bug-reports/mobile/`](../bug-reports/mobile/) (met toestel, Android-versie en app-versie).

| Scenario | Bug |
|---|---|
| M10 "Ongeldige waarde toont de foutmelding van de server ..." (5 voorbeelden) | [MOB-BUG-01](../bug-reports/mobile/MOB-BUG-01-invalid-filter-values-silently-ignored.md) |
| M13 "Zoeken zonder verbinding toont een melding ..." | [MOB-BUG-02](../bug-reports/mobile/MOB-BUG-02-offline-search-shows-stale-results.md) |
| M17 "De langst wachtende krijgt de vrijgekomen plaats ..." | [MOB-BUG-03](../bug-reports/mobile/MOB-BUG-03-waitlist-promotes-wrong-student.md) |

Resultaat in de officiële runs ([run #4](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/48083859807), [run #5](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/48103607446)): 60 scenario's, telkens deze 7 rood en gekoppeld aan hun bugrapport. In run #4 faalde daarnaast M13 "Inloggen zonder verbinding" op testtiming (zie de hoofd-README).

## Pipeline (`.github/workflows/mobile-tests.yml`)

- Draait op een Ubuntu-runner met KVM en een Android 14-emulator (API 34, `google_apis`, profiel **Pixel 6**,
  scherm teruggezet naar 720x1600 @ 320 dpi). Het standaardprofiel is 320x640: daarop past amper één cursuskaart
  onder het filterpaneel. De volle 1080x2400 is met software-rendering te zwaar voor de runner.
- Triggers: een pull request dat `mobile-tests/**` wijzigt, of manueel (`workflow_dispatch`, met keuze van
  suite (`full` of `smoke`), eigen Cucumber-tags en server). Een PR draait de smoke-suite (`@smoke`, 6 scenario's);
  manueel en via *Full test suite* (`full-suite.yml`) draait standaard alles behalve `@wip`.
- Allure: scenario's met `@issue=MOB-BUG-..` linken in het rapport naar hun bugrapport (artifact `allure-report-mobile-<nr>`).
- Het AVD wordt na de eerste run in de cache bewaard, ook als de tests falen.
- Systeemdialogen ("Pixel Launcher isn't responding") worden voor elk scenario gesloten met "Close app".
  Op een trage runner liggen ze anders over de app. Is de UI-boom onbereikbaar, dan gaan we eerst naar HOME.
- Is het loginscherm na de app-reset niet binnen 30 s bereikbaar (emulator-UI hangt), dan start de hook een nieuwe
  Appium-sessie en reset de app opnieuw, nog vóór de eerste stap. Echte bugs kunnen zo nooit groen worden.
- Bij een falend scenario: screenshot en page source in het artifact `mobile-failures-<run>`, en een compacte
  page source (`DUMP_UI=true`) in het log van de job.

## Probleemoplossing

| Probleem | Oplossing |
|---|---|
| `QA_PASSWORD is niet gezet` | `mobile-tests/.env` aanmaken of de omgevingsvariabele zetten. |
| `Token ophalen mislukt ... invalid_grant` | Wachtwoord in `.env` klopt niet. |
| `Could not start a new session` / connection refused | Draait Appium (`appium`) en ziet `adb devices` de emulator? |
| `AppiumBy.id(...)` vindt niets | De capability `appium:disableIdLocatorAutocompletion` moet aan staan (gebeurt in `DriverManager`); in Appium Inspector ook toevoegen. |
| Alles traag | Emulator met hardwareversnelling starten; geen tweede emulator tegelijk. |
