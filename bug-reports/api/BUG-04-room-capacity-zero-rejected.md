# BUG-04 – Locatie aanmaken met roomCapacity 0 wordt geweigerd, terwijl de specificatie 0 toelaat

> **Bevestigd** met eigen Postman-run op 20/10/2026 (08:47) en met GitHub Actions run #1: TC05.02 faalt met `Status is 201: expected response to have status code 201 but got 400`.

| Veld | Waarde |
|---|---|
| ID | BUG-04 |
| Ernst / prioriteit | Minor / Midden |
| User story | US-23 – Locatie aanmaken |
| Endpoint | `POST /api/admin/locations` |
| Rol / token | ADMIN (admin.test) |
| Omgeving | Team 2 – `https://qacademyb.duckdns.org` |
| Gevonden door | TC05.02 (grenswaarde roomCapacity 0, extra call), run 20/10/2026 |
| Status | Open |

## Omschrijving
`roomCapacity` is optioneel en heeft in de Swagger (`LocationRequest`) een ondergrens van 0. De SUT weigert echter de waarde 0 en vraagt "greater than 0". De implementatie wijkt dus af van zijn eigen specificatie: de grenswaarde 0 is volgens de spec geldig maar wordt als fout behandeld.

## Verwacht resultaat
`201 Created` met `roomCapacity: 0` (grenswaarde, minimum 0 volgens de Swagger).

## Werkelijk resultaat
`400 Bad Request` met de melding `roomCapacity must be greater than 0`.

## Stappen om te reproduceren
1. Token van admin.test.
2. Stuur:

```http
POST /api/admin/locations
Authorization: Bearer <admin token>
Content-Type: application/json

{
  "name": "QA Zaal test",
  "address": "Teststraat 1",
  "city": "Hasselt",
  "country": "Belgie",
  "roomCapacity": 0
}
```

## Bewijs
```json
{"timestamp":"2026-10-20T06:50:22.171502195Z","status":400,"error":"Bad Request",
 "message":"roomCapacity must be greater than 0"}
```

Postman-run van 20/10/2026: `TC05.02 Locatie aanmaken (roomCapacity 0)` – `Status is 201 | expected response to have status code 201 but got 400`.

Huidige collectie: `TC05.02 Locatie aanmaken (geldig) en grenswaarde roomCapacity 0` – `roomCapacity 0 (ondergrens) geeft 201 | status: expected 400 to deeply equal 201`.

## Gevolgschade in de testsuite
Tot 30/11/2026 maakte TC05.02 `loc2` aan met `roomCapacity 0`. Door deze bug bestond `loc2` niet, waardoor TC05.03, TC05.04, TC05.07, TC05.09 en TC05.10 meefaalden (URL `/locations/null`) en de rest van de locatie-CRUD niet echt getest werd.

Sindsdien maakt TC05.02 `loc2` aan met `roomCapacity 1` en test het de grenswaarde 0 in een aparte call (`roomCapacity 0 (ondergrens) geeft 201`). Die call ruimt de locatie zelf op als de SUT ze toch aanmaakt. Deze bug geeft nu precies 1 rode assertie; TC05.03 t/m TC05.10 zijn groen ([run #4](https://github.com/GijsColsonPXL/automated-software-testing-team02/actions/runs/48083859807)).

## Niet getest
Of `PUT /api/admin/locations/{id}` met `roomCapacity: 0` ook geweigerd wordt, is niet apart getest.
