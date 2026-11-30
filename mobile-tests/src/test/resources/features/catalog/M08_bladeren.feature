# language: nl
@M8 @catalog @gesture @author_Gijs_Colson
Functionaliteit: M8 - Door de catalogus bladeren (scroll-gebaar)
  Als gebruiker wil ik door de catalogus bladeren: 5 cursussen per pagina, het totaal bovenaan,
  Load more zonder dubbels en "End of list" op de laatste pagina. De Load more-knop staat
  onderaan buiten beeld: de test vindt hem met het scroll-gebaar.

  Achtergrond:
    Gegeven er zijn 12 gepubliceerde cursussen met het label "Blader"

  Scenario: Load more laadt telkens 5 nieuwe cursussen tot "End of list", zonder dubbels
    Gegeven ik bekijk de catalogus als gast
    Als ik in de catalogus zoek op het label "Blader"
    Dan toont de catalogus "12 courses"
    En staan er 5 cursussen in de lijst
    Als ik naar beneden scrol en op Load more tik
    Dan staan er 10 verschillende cursussen in de lijst
    Als ik naar beneden scrol en op Load more tik
    Dan staan er 12 verschillende cursussen in de lijst
    En zie ik "End of list" onderaan de lijst
    En is er geen Load more-knop meer
    En zijn alle 12 cursussen met het label "Blader" precies één keer getoond

  Scenario: Een cursus die buiten beeld staat wordt gevonden met scrollen en kan geopend worden
    Gegeven ik bekijk de catalogus als gast
    Als ik in de catalogus zoek op het label "Blader"
    En ik twee keer Load more gebruik
    En ik scrol tot de laatst aangemaakte cursus met het label "Blader" en ze open
    Dan zie ik het detail van die cursus
