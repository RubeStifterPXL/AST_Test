# QAcademy web-tests (Playwright for Java)

End-to-end browsertests voor de web interface van QAcademy (team 2), tegen de echte backend, database en Keycloak.
Java 21, Playwright 1.49, JUnit 5, AssertJ, PDFBox (certificaat-PDF lezen), Jackson (API-setup).

## Snel starten

Vereist: **JDK 21 of nieuwer** (`java -version`). Maven installeren hoeft niet: de Maven Wrapper (`mvnw`) in deze map downloadt de juiste Maven-versie (3.9.9) zelf.

```bash
cd web-tests
cp .env.example .env               # Windows: copy .env.example .env ; vul QA_PASSWORD in
./mvnw exec:java@install-browsers  # eenmalig: Chromium + OS-afhankelijkheden
./mvnw test                        # volledige suite, headless
```

Windows (`cmd` of PowerShell): `mvnw` in plaats van `./mvnw`, bv. `mvnw test`. De voorbeelden hieronder gebruiken `./mvnw`.

| Wat | Commando |
|---|---|
| Eén groep (JUnit-tag) | `./mvnw test -Dgroups=catalog` · `"-Dgroups=student \| certificates"` · `-Dgroups=e2e` |
| Eén user story | `./mvnw test -Dgroups=US-12` |
| Eén klasse / methode | `./mvnw test -Dtest=CertificateTest` · `-Dtest=CertificateTest#downloadedPdfContainsAllDetails` |
| Andere browser | `BROWSER=firefox ./mvnw test` (eerst `./mvnw exec:java@install-browsers -Dbrowser.install=firefox`) |
| Browser zichtbaar | `HEADLESS=false SLOW_MO_MS=300 ./mvnw test -Dtest=LoginLogoutTest` |
| Geen retry | `./mvnw test -Dretries=0` |
| HTML-rapport | `./mvnw surefire-report:report-only site -DgenerateReports=false` → `target/reports/surefire.html` |
| Trace bekijken | `npx playwright show-trace target/artifacts/traces/<test>.zip` of https://trace.playwright.dev |

Omgevingsvariabelen zetten: PowerShell `$env:BROWSER='firefox'; mvnw test` · cmd `set BROWSER=firefox` en daarna `mvnw test`.

## Configuratie

Alles via omgevingsvariabelen (CI: GitHub secrets/variables) of `web-tests/.env` lokaal; dezelfde code draait lokaal en in CI.

| Variabele | Standaard | Doel |
|---|---|---|
| `QA_PASSWORD` | **verplicht**, geen standaard | wachtwoord van de testgebruikers |
| `BASE_URL` | `https://qacademyb.duckdns.org` | frontend + API (team 2) |
| `KEYCLOAK_URL` | `https://qacademy-auth.duckdns.org` | Keycloak |
| `BROWSER` | `chromium` | `chromium`, `firefox`, `webkit` |
| `HEADLESS` / `SLOW_MO_MS` | `true` / `0` | debuggen |
| `TIMEOUT_MS` | `15000` | timeout voor acties en asserties |
| `TRACE_ALWAYS` | `false` | ook traces van geslaagde tests bewaren |
| `TRACES` | `true` | Playwright-traces opnemen; staat in CI op `false` (een trace bevat ingetypte wachtwoorden en Bearer-tokens). Screenshots van gefaalde tests blijven, ook in het Allure-rapport |
| `USER_ADMIN`, `USER_INSTRUCTOR`, `USER_STUDENT_1..3` | testgebruikers uit de opdracht | andere accounts gebruiken |

## Structuur en design patterns

```
src/test/java/be/pxl/qacademy/
├── config/      Config (env/.env), TestUser (rollen en accounts)
├── api/         ApiClient (Keycloak-token per gebruiker), QAcademyApi (setup/opruimen via REST)
├── factories/   CourseBuilder (Builder), TestCourse, TestDataTracker (opruimen), RunId (unieke data)
├── fixtures/    BaseUiTest (browser, context per gebruiker, cleanup), AuthState (ingelogde sessie per rol),
│                FailureArtifacts (trace + screenshot bij falen)
├── pages/       Page Objects: één klasse per pagina + NavBar + KeycloakLoginPage
├── support/     @Author, PdfText
└── tests/       per epic: catalog, auth, student, certificates, instructor, admin, e2e
```

- **Page Object Model**: tests bevatten geen locators. Elke pagina is een klasse die enkel `data-testid`-locators gebruikt (de standaard van Playwright, robuust tegen tekst- en stijlwijzigingen).
- **Builder / Factory**: `aCourse().titled("Waitlist").waitlist().maxSubscribers(1).withModule(..).create()` maakt een eigen cursus via de API (aanmaken, modules, locatie, datums, instructor, publiceren) en registreert ze voor opruiming.
- **Fixtures**: `pageAs(TestUser.STUDENT_1)` geeft een pagina die al ingelogd is. `AuthState` logt per rol één keer echt in via de Keycloak-pagina en hergebruikt de cookies (storage state in `target/.auth`, gitignored). `anonymousPage()` geeft een pagina zonder login.
- **Scheiding**: pagina's (`pages/`), testdata (`factories/`, `api/`) en tests (`tests/`).

## Testdata: onafhankelijk en herhaalbaar

- Elke test maakt **zijn eigen cursus** met titel/slug `QA <run-id> <label> <uniek>`; `instructor.test` wordt docent. Zoekopdrachten in de catalogus gebruiken die unieke titel, zodat data van teamgenoten of andere pipelines het resultaat niet beïnvloedt.
- De demo-cursussen worden enkel **gelezen** (`CatalogBrowseTest`, `CourseDetailTest.demoCourseDetail`).
- Na elke test ruimt `TestDataTracker` op: cursus verwijderen, of annuleren als ze inschrijvingen had (verwijderen is dan geblokkeerd, US-16). Aangemaakte gebruikers worden uitgeschakeld (er is geen delete).
- Eén locatie per run (`QA Campus <run-id>`), gedeeld door alle cursussen van die run.
- **Nooit** *Admin → Reset test data* in een test: dat wist de inschrijvingen van het hele team. `AdminHomePage` heeft er bewust geen methode voor.
- Setup via de API faalt luid (`expectOk()`) met de echte HTTP-fout, zodat een setupfout nooit als SUT-bug in het rapport staat.

## User stories en tests

Elke testklasse heeft `@Tag("US-xx")`, een `@Tag` per epic en `@Author`. Zeven stories hebben een tweede testklasse met een andere aanpak (andere invalshoek, techniek of randgevallen), zodat er 24 klasse-story-combinaties zijn: genoeg voor 3 x 8 eigen stories (overlap is toegelaten zolang elk zijn eigen test schrijft). Elk teamlid heeft zijn eigen klassen met `@Author` op zijn naam gecommit **vanuit zijn eigen GitHub-account** (één commit per story), zodat de git-historiek en de annotatie hetzelfde zeggen. De E2E-test is van het hele team (`Authors.TEAM`).

| US | Story | Testklasse | Tests | Auteur |
|---|---|---|---|---|
| US-01 | Gepubliceerde cursussen bekijken | `catalog/CatalogBrowseTest` | 6 | Rube Stifter |
| US-02 | Filteren (zoekterm, prijs, gratis, leeftijd, upcoming, combinaties, grenswaarden) | `catalog/CatalogFilterTest` | 16 | Rube Stifter |
| US-02 | Filteren: grenswaarden rond 100 EUR en orakel UI = API (2e aanpak) | `catalog/CatalogFilterConsistencyTest` | 13 | Gijs Colson |
| US-03 | Bladeren door de pagina's | `catalog/CatalogPaginationTest` | 5 | Rube Stifter |
| US-04 | Cursusdetail met modules | `catalog/CourseDetailTest` | 7 | Rube Stifter |
| US-05 | Inloggen en uitloggen (geldig/ongeldig) | `auth/LoginLogoutTest` | 4 | Rube Stifter |
| US-05 | Sessiegedrag: elke rol, deep link na login, echt uitgelogd (2e aanpak) | `auth/LoginSessionTest` | 9 | Gijs Colson |
| US-06 | Student: geen admin/instructor-toegang (ook rechtstreekse URL's) | `auth/StudentAuthorizationTest` | 12 | Rube Stifter |
| US-06 | Rollenmatrix: exact de toegelaten navigatielinks per rol (2e aanpak) | `auth/RoleNavigationMatrixTest` | 7 | Gijs Colson |
| US-07 | Instructor: geen admin-toegang | `auth/InstructorAuthorizationTest` | 8 | Rube Stifter |
| US-08 | Inschrijven: gratis en betaald (+ betalen) | `student/SubscribeTest` | 5 | Flor Martens |
| US-08 | Inschrijven als gebruikersreis, zonder rechtstreekse URL's (2e aanpak) | `student/SubscribeJourneyTest` | 4 | Gijs Colson |
| US-09 | Eigen inschrijvingen, aanwezigheden, resultaten | `student/MyOverviewTest` | 5 | Flor Martens |
| US-10 | Volle cursus: HARD_CAP en WAITLIST | `student/CapacityTest` | 4 | Flor Martens |
| US-10 | Capaciteit in volgorde (max-1, max, max+1) en vrijgekomen plaats, alles via UI (2e aanpak) | `student/CapacityBoundaryTest` | 4 | Gijs Colson |
| US-11 | Annuleren en doorschuiven wachtlijst | `student/CancelSubscriptionTest` | 5 | Flor Martens |
| US-12 | Certificaat bekijken en PDF downloaden | `certificates/CertificateTest` | 6 | Rube Stifter |
| US-12 | Certificaatregels: 'geslaagd' beslist, uniek nummer, eigen PDF (2e aanpak) | `certificates/CertificateRulesTest` | 4 | Gijs Colson |
| US-13 | My courses: enkel toegewezen cursussen | `instructor/MyCoursesTest` | 4 | Flor Martens |
| US-14 | Inschrijvingen zonder e-mailadressen | `instructor/InstructorEnrollmentsTest` | 4 | Flor Martens |
| US-15 | Aanwezigheid en resultaten, enkel eigen cursus | `instructor/InstructorAttendanceAndResultsTest` | 7 | Flor Martens |
| US-16 | Cursussen en modules beheren | `admin/AdminCourseManagementTest` | 9 | Gijs Colson |
| US-16 | Effect van admin-acties op de publieke catalogus (2e aanpak) | `admin/AdminCourseLifecycleTest` | 4 | Flor Martens |
| US-17 | Locaties en gebruikers beheren | `admin/AdminLocationTest`, `admin/AdminUserTest` | 5 + 7 | Gijs Colson |
| E2E | Levenscyclus cursus (2 modules, max 2, inschrijven, aanwezigheid, resultaat, certificaat) | `e2e/CourseLifecycleE2ETest` | 1 (7 stappen) | Team |

Verdeling per teamlid (elk minstens 8 eigen user stories):

| Teamlid | User stories | Klassen |
|---|---|---|
| Rube Stifter | US-01, 02, 03, 04, 05, 06, 07, 12 | 8 |
| Flor Martens | US-08, 09, 10, 11, 13, 14, 15, 16 | 8 |
| Gijs Colson | US-02, 05, 06, 08, 10, 12, 16, 17 | 9 |
| Team | E2E | 1 |

Autorisatie per rol wordt systematisch getest: per rol de navbar, rechtstreekse URL's naar elke admin-, instructor- en studentpagina (geparametriseerd) en de controle dat de juiste rol wél binnen kan.

## Verwachte rode tests (SUT-bugs)

Een test faalt alleen door een bug in de toepassing. Elke rode test heeft een bugrapport in [`../bug-reports/web/`](../bug-reports/web/):

| Test | Bug |
|---|---|
| `CatalogBrowseTest.draftCourseIsNotListed`, `cancelledCourseIsNotListed` | [WEB-BUG-01](../bug-reports/web/WEB-BUG-01-catalog-shows-draft-and-cancelled-courses.md) |
| `InstructorEnrollmentsTest.instructorDoesNotSeeEmailAddresses` | [WEB-BUG-02](../bug-reports/web/WEB-BUG-02-instructor-sees-student-emails.md) |
| `CancelSubscriptionTest.freedSeatGoesToOldestWaitlistedStudent` | [WEB-BUG-03](../bug-reports/web/WEB-BUG-03-waitlist-promotes-newest-student.md) |
| `CancelSubscriptionTest.cancelPendingPayment` | [WEB-BUG-04](../bug-reports/web/WEB-BUG-04-no-cancel-button-for-pending-payment.md) |

In de run op alle browsers ([run #11](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/44043160609), Chromium, Firefox en WebKit, 3 x 165 tests) falen in elke browser exact deze 5 tests en geen andere: de bugs zijn reproduceerbaar en niet browsergebonden.

Officiële runs (*Full test suite*, Chromium, 165 tests in 3 shards): [run #4](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/48083859807) en [run #5](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/48103607446): exact dezelfde 5 tests rood, ook na de retry.

### Flaky tests (onderzocht)

Een test die pas na de retry slaagt, staat in de job summary onder "Flaky tests" en wordt hier onderzocht.

| Run | Browser / shard | Test | Fout bij eerste poging | Oorzaak | Conclusie |
|---|---|---|---|---|---|
| [#11](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/44043160609) | firefox / catalog-auth-admin | `CatalogPaginationTest.pagesSplitTheResultWithoutOverlap` | `TimeoutError` op `catalog.apply()` (regel 48): geen antwoord van `GET /api/public/courses` binnen de timeout | Omgeving: 9 jobs (3 browsers x 3 shards) liepen tegelijk tegen dezelfde QAcademy-server; de catalogus-API antwoordde te traag. De testdata is uniek per run (eigen prefix), dus geen interferentie tussen tests. | Geen fout in de test of de SUT-logica; slaagde bij de retry en in elke andere run (Chromium, WebKit, alle PR-runs). Geen aanpassing. Komt het terug, dan de timeout van `apply()` verhogen of de matrix met `max-parallel` beperken. |
| [#3](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/48070256982) en [#4](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/48083859807) (full suite) | chromium / catalog-auth-admin | `AdminCourseManagementTest.editAndPublish` | `Locator expected to have count: 1` in `AdminCourseEditPage.location()`: de optie "QA Campus <run-id>" zat niet in de locatielijst | Testfout (volgorde-afhankelijk): de test vroeg de run-locatie pas op **na** het openen van de edit-pagina. Was dit de eerste test in de JVM die die locatie nodig had, dan werd ze pas aangemaakt nadat de pagina de lijst al geladen had. Bij de retry bestond ze al. Surefire kiest de klassevolgorde per runner, daarom niet in elke run (niet in #5). | Opgelost in de test: de locatie wordt aangemaakt vóór het openen van de pagina. Geen fout in de SUT. |

## Tonen dat een test iets controleert

Branch `experiment/mutation-check` verandert in 5 tests bewust de verwachte waarde (catalogusfilter, PDF-inhoud, aanwezigheid, autorisatie, E2E-certificaat). Die 5 tests worden daar rood; alle andere uitkomsten blijven gelijk (bewijs: [run #12](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/44046182562): 10 rode tests = deze 5 + de 5 gekende bugs). Die branch wordt **niet** gemerged.

## Probleemoplossing

| Probleem | Oplossing |
|---|---|
| `QA_PASSWORD is niet gezet` | `web-tests/.env` aanmaken of de omgevingsvariabele zetten. |
| `Token ophalen mislukt ... invalid_grant` | Wachtwoord in `.env` klopt niet (let op tikfouten zoals `1` in plaats van `!`). Controleer met `findstr QA_PASSWORD .env`. |
| `./mvnw: Permission denied` (Linux/macOS) | `chmod +x mvnw`, of `sh ./mvnw ...` |
| `Setup-request mislukt: ... HTTP 401` | Wachtwoord of Keycloak-URL fout; client `qacademy-test-tools` moet password grant toelaten. |
| `Gebruiker ... niet gevonden` | Het account moet minstens één keer ingelogd hebben; `QAcademyApi.userId` doet dat zelf. |
| Nav-links "niet zichtbaar" | Venster te smal: de navbar klapt in onder 992 px. De tests gebruiken 1440 x 900. |
| Alles traag of time-outs | Draait een teamgenoot tegelijk met een reset? Afspreken, of de concurrency-groep in CI laten werken. |
