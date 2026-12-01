# language: nl
@M5 @catalog @author_Rube_Stifter
Functionaliteit: M5 - Catalogus bekijken als gast
  Als gast wil ik de catalogus bekijken zonder account.

  Achtergrond:
    Gegeven er is een gepubliceerde cursus "de gastcursus" met 2 modules

  @smoke
  Scenario: Een gast ziet de catalogus en een Log in-knop bovenaan
    Gegeven de app staat op het loginscherm
    Als ik de catalogus open als gast
    Dan is de titel van het scherm "Catalog (guest)"
    En staat er bovenaan een Log in-knop
    En vind ik "de gastcursus" via de zoekfunctie

  Scenario: Een gast ziet het detail met "Log in to subscribe" in plaats van Subscribe
    Gegeven ik bekijk de catalogus als gast
    Als ik het detail van "de gastcursus" open
    Dan zie ik de titel en de 2 modules van "de gastcursus"
    En zie ik de knop "Log in to subscribe"
    En zie ik geen knop "Subscribe"

  Scenario: Log in to subscribe brengt de gast naar het loginscherm
    Gegeven ik bekijk de catalogus als gast
    Als ik het detail van "de gastcursus" open
    En ik op "Log in to subscribe" tik
    Dan sta ik op het loginscherm
