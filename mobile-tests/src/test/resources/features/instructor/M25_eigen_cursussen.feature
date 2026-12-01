# language: nl
@M25 @instructor @author_Flor_Martens
Functionaliteit: M25 - Enkel mijn eigen cursussen zien
  Als instructor wil ik op My courses enkel de cursussen zien waaraan ik ben toegewezen, met aantal.

  @smoke
  Scenario: De lijst toont exact de toegewezen cursussen en het juiste aantal
    Gegeven er is een gepubliceerde cursus "cursus A" gegeven door "instructor 2"
    En er is een gepubliceerde cursus "cursus B" gegeven door "instructor 2"
    En er is een gepubliceerde cursus "cursus van een collega" gegeven door "instructor 3"
    En ik ben ingelogd als "instructor 2"
    Dan toont My courses van de instructor "2 courses"
    En bevat My courses van de instructor exact "cursus A" en "cursus B"

  Scenario: Een instructor zonder toewijzingen krijgt een melding
    Gegeven er is een gepubliceerde cursus "cursus van een collega" gegeven door "instructor 3"
    En ik ben ingelogd als "instructor 4"
    Dan zie ik "You are not assigned to any course."
