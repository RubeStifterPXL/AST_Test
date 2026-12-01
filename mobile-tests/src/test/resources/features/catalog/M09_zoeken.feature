# language: nl
@M9 @catalog @author_Gijs_Colson
Functionaliteit: M9 - Zoeken op tekst
  Als gebruiker wil ik zoeken op tekst: enkel overeenkomende cursussen, en een duidelijke
  melding als er niets overeenkomt.

  Achtergrond:
    Gegeven er is een gepubliceerde cursus "de Kiwi-cursus" met het label "Zoek Kiwi"
    En er is een gepubliceerde cursus "de Mango-cursus" met het label "Zoek Mango"

  @smoke
  Scenario: Zoeken met de knop toont enkel de overeenkomende cursus
    Gegeven ik bekijk de catalogus als gast
    Als ik in de catalogus zoek op het label "Zoek Kiwi"
    Dan toont de catalogus "1 course"
    En staat "de Kiwi-cursus" in de lijst
    En staat "de Mango-cursus" niet in de lijst

  Scenario: Zoeken met de zoektoets van het toetsenbord werkt ook
    Gegeven ik bekijk de catalogus als gast
    Als ik met de toetsenbordtoets zoek op het label "Zoek Mango"
    Dan staat "de Mango-cursus" in de lijst
    En staat "de Kiwi-cursus" niet in de lijst

  Scenario: Zoeken is niet hoofdlettergevoelig
    Gegeven ik bekijk de catalogus als gast
    Als ik in de catalogus zoek op het label "ZOEK KIWI" in hoofdletters
    Dan staat "de Kiwi-cursus" in de lijst

  Scenario: Geen resultaat geeft een duidelijke melding
    Gegeven ik bekijk de catalogus als gast
    Als ik in de catalogus zoek op een unieke tekst die nergens voorkomt
    Dan zie ik de melding "No courses match your search."
