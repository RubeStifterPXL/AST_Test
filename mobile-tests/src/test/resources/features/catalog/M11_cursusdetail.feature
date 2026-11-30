# language: nl
@M11 @catalog @author_Gijs_Colson
Functionaliteit: M11 - Het detail van een cursus zien
  Als gebruiker wil ik het detail van een cursus zien: titel, prijs, datums in de tijdzone van
  het toestel, locatie, capaciteit/beleid, minimumleeftijd, beschrijving en genummerde modules.

  Scenario: Een betaalde wachtlijstcursus toont al haar gegevens
    Gegeven er is een gepubliceerde cursus "de detailcursus" met:
      | prijs           | 125.50                       |
      | beleid          | WAITLIST                     |
      | plaatsen        | 7                            |
      | minimumleeftijd | 16                           |
      | beschrijving    | Detailtest met drie modules. |
      | modules         | Intro, Verdieping, Examen    |
    En ik bekijk de catalogus als gast
    Als ik het detail van "de detailcursus" open
    Dan toont het detail de titel van "de detailcursus"
    En toont het detail de prijs "€125.50"
    En toont het detail de start- en einddatum van "de detailcursus" in de tijdzone van het toestel
    En toont het detail de locatie van "de detailcursus"
    En toont het detail de capaciteit "7 places - Waitlist when full"
    En toont het detail "Minimum age: 16"
    En toont het detail de beschrijving "Detailtest met drie modules."
    En toont het detail de modules "1. Intro", "2. Verdieping", "3. Examen" in die volgorde

  Scenario: Een gratis HARD_CAP-cursus zonder leeftijdsgrens
    Gegeven er is een gepubliceerde cursus "de gratis detailcursus" met:
      | beleid   | HARD_CAP |
      | plaatsen | 3        |
      | modules  | Enige    |
    En ik bekijk de catalogus als gast
    Als ik het detail van "de gratis detailcursus" open
    Dan toont het detail de prijs "Free"
    En toont het detail de capaciteit "3 places - Hard cap"
    En toont het detail geen minimumleeftijd
    En toont het detail de modules "1. Enige" in die volgorde
