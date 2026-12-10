# MOB-BUG-03 – Vrijgekomen plaats gaat niet naar de langst wachtende student

| Veld | Waarde |
|---|---|
| Bug-ID | MOB-BUG-03 (zelfde oorzaak als API [BUG-02](../api/BUG-02-waitlist-promotes-newest-subscriber.md) en [WEB-BUG-03](../web/WEB-BUG-03-waitlist-promotes-newest-student.md)) |
| User story | M17 – Als student wil ik weten wat er gebeurt als een cursus vol is (wachtlijst) |
| Scherm | My courses (`subscriptions-list`, `subscription-status-<slug>`) |
| Rol | Student (3 accounts per run: `student`, `student 2`, `student 3`) |
| Toestel | CI: Android-emulator `google_apis` x86_64, profiel Pixel 6, scherm 720x1600 @ 320 dpi |
| Android-versie | Android 14 (API 34) |
| App-versie | 1.0.0 (versionCode 1), `mobile-tests/apk/qacademy-team2.apk` |
| Server | Team 2 – https://qacademyb.duckdns.org |
| Ernst / prioriteit | Hoog / Hoog |
| Scenario | `features/student/M17_volle_cursus.feature` – "De langst wachtende krijgt de vrijgekomen plaats, niet de laatst gekomene" |
| Reproduceerbaar | Ja, in elke CI-run |
| Status | Open |

## Precondities
Het scenario maakt via de API een gepubliceerde WAITLIST-cursus met 1 plaats aan. Daarna schrijven via de API in deze volgorde in: `student 3` (krijgt de plaats), `student` (wachtlijst, eerste), `student 2` (wachtlijst, tweede).

## Stappen om te reproduceren
1. Log in de app in als `student`. Onder **My courses** staat de cursus met status "On waitlist".
2. `student 3` annuleert zijn inschrijving (via de API, of in de app onder My courses → Cancel).
3. Ga als `student` naar een andere tab en terug naar **My courses**, zodat de lijst opnieuw laadt.

## Verwacht resultaat
Volgens M17 (wachtlijst): de vrijgekomen plaats gaat naar de student die het langst wacht. `student` krijgt de status "Confirmed".

## Actueel resultaat
`student` blijft op "On waitlist" staan. De plaats gaat naar de laatst ingeschreven student (`student 2`), net zoals in de API (BUG-02) en de webapp (WEB-BUG-03).

```
org.openqa.selenium.TimeoutException: Expected condition failed:
status van qa-<run>-wachtlijstcursus-<id> wordt 'Confirmed'
```

Page source op het moment van falen (uittreksel):
```
TextView id=subscription-status-qa-…-wachtlijstcursus-83r6n6158 t="On waitlist"
```

## Bewijs
- CI-runs (*Full test suite* op `main`): [run #4](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/48083859807) en [run #5](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/48103607446).
- Screenshot en page source: artifact `mobile-failures-<run>` → `De_langst_wachtende_krijgt_de_vrijgekomen_plaats_niet_de_laatst_gekomene.png` / `.xml`.

## Impact
Studenten die het eerst op de wachtlijst stonden, verliezen hun plaats aan later ingeschreven studenten. Dit is oneerlijk en in strijd met de user story. De fout zit in de backend, dus elke client (API, web, mobiel) heeft er last van.
