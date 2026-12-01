# language: nl
@M10 @catalog @author_Gijs_Colson
Functionaliteit: M10 - Filteren
  Als gebruiker wil ik filteren op gratis, upcoming, maximumprijs en leeftijd, gecombineerd met
  elkaar en met de zoektekst (EN). Ongeldige waarden tonen de fout van de server, zonder crash.

  Achtergrond:
    Gegeven deze gepubliceerde cursussen met het label "Filter":
      | naam          | prijs  | minimumleeftijd | start          |
      | gratis        |        |                 | over 30 dagen  |
      | goedkoop      | 50.00  |                 | over 30 dagen  |
      | duur          | 150.00 |                 | over 30 dagen  |
      | volwassen     | 20.00  | 18              | over 30 dagen  |
      | voorbij       |        |                 | 3 dagen geleden |

  Scenario: Free courses only toont enkel gratis cursussen
    Gegeven ik zoek in de catalogus als gast op het label "Filter"
    Als ik de filter "Free courses only" aanzet en toepas
    Dan staan exact deze cursussen met het label "Filter" in de lijst: gratis, voorbij

  Scenario: Upcoming only verbergt cursussen die al gestart zijn
    Gegeven ik zoek in de catalogus als gast op het label "Filter"
    Als ik de filter "Upcoming only" aanzet en toepas
    Dan staan exact deze cursussen met het label "Filter" in de lijst: gratis, goedkoop, duur, volwassen

  Abstract Scenario: Max price is een bovengrens inclusief de grenswaarde (<maximum>)
    Gegeven ik zoek in de catalogus als gast op het label "Filter"
    Als ik de maximumprijs "<maximum>" invul en toepas
    Dan staan exact deze cursussen met het label "Filter" in de lijst: <verwacht>

    Voorbeelden:
      | maximum | verwacht                               |
      | 0       | gratis, voorbij                        |
      | 49.99   | gratis, voorbij, volwassen             |
      | 50      | gratis, voorbij, volwassen, goedkoop   |

  Abstract Scenario: Age toont cursussen zonder leeftijdsgrens of met minimumleeftijd <= waarde (<leeftijd>)
    Gegeven ik zoek in de catalogus als gast op het label "Filter"
    Als ik de leeftijd "<leeftijd>" invul en toepas
    Dan staan exact deze cursussen met het label "Filter" in de lijst: <verwacht>

    Voorbeelden:
      | leeftijd | verwacht                                       |
      | 17       | gratis, goedkoop, duur, voorbij                |
      | 18       | gratis, goedkoop, duur, voorbij, volwassen     |

  Scenario: Filters combineren met elkaar en met de zoektekst (EN)
    Gegeven ik zoek in de catalogus als gast op het label "Filter"
    Als ik de filter "Upcoming only" aanzet
    En ik de maximumprijs "60" invul en toepas
    Dan staan exact deze cursussen met het label "Filter" in de lijst: gratis, goedkoop, volwassen

  Scenario: Reset wist alle filters; daarna zijn alle cursussen weer zichtbaar
    Gegeven ik zoek in de catalogus als gast op het label "Filter"
    En ik de filter "Free courses only" aanzet
    En ik de leeftijd "17" invul en toepas
    Als ik de filters reset
    Dan staan alle filtervelden leeg en uit
    Als ik in de catalogus zoek op het label "Filter"
    Dan staan exact deze cursussen met het label "Filter" in de lijst: gratis, goedkoop, duur, volwassen, voorbij

  @issue=MOB-BUG-01
  Abstract Scenario: Ongeldige waarde toont de foutmelding van de server en de app crasht niet (<veld> = <waarde>)
    Gegeven ik bekijk de catalogus als gast
    Als ik in het filterveld "<veld>" de waarde "<waarde>" invul en toepas
    Dan zie ik in de catalogus de foutmelding "<fout>"
    En draait de app nog

    Voorbeelden:
      | veld      | waarde | fout                          |
      | Age       | 121    | age must be between 0 and 120 |
      | Age       | -1     | age must be between 0 and 120 |
      | Age       | 12.5   | age must be a number          |
      | Max price | -5     | maxPrice must be >= 0         |
      | Max price | abc    | maxPrice must be a number     |

  Abstract Scenario: Grenswaarden die wel geldig zijn geven geen fout (<veld> = <waarde>)
    Gegeven ik zoek in de catalogus als gast op het label "Filter"
    Als ik in het filterveld "<veld>" de waarde "<waarde>" invul en toepas
    Dan is er geen foutmelding in de catalogus

    Voorbeelden:
      | veld      | waarde |
      | Age       | 0      |
      | Age       | 120    |
      | Max price | 0      |
