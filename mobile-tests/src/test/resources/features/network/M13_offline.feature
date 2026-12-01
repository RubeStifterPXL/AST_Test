# language: nl
@M13 @network @author_Rube_Stifter
Functionaliteit: M13 - Begrijpen dat ik offline ben (netwerktest)
  Als gebruiker wil ik begrijpen dat ik offline ben. De test zet wifi én mobiele data uit en
  zet ze na het scenario altijd terug aan, ook als het scenario faalt (zie Hooks).

  Achtergrond:
    Gegeven er is een gepubliceerde cursus "de offlinecursus" met 1 module

  @smoke
  Scenario: Offline-balk verschijnt en verdwijnt weer na het herstellen van de verbinding
    Gegeven ik bekijk de catalogus als gast
    Als het toestel offline gaat
    Dan zie ik bovenaan "You are offline"
    En blijven de reeds geladen cursussen zichtbaar
    Als het toestel weer online gaat
    Dan verdwijnt de offline-balk

  Scenario: Een scherm dat niets kan tonen biedt Retry; na herstel lukt opnieuw proberen
    Gegeven ik zoek "de offlinecursus" in de catalogus als gast
    Als het toestel offline gaat
    En ik het detail van "de offlinecursus" open
    Dan zie ik de foutmelding "No connection. Check your network and try again."
    En is er een Retry-knop
    Als het toestel weer online gaat
    En ik op Retry tik
    Dan zie ik het detail van "de offlinecursus"

  Scenario: Inloggen zonder verbinding toont een duidelijke melding en verandert niets
    Gegeven de app staat op het loginscherm
    En het toestel is offline
    Als ik inlog als "student 1"
    Dan zie ik de loginfout "No connection. Check your network and try again."
    En ik blijf op het loginscherm
    Als het toestel weer online gaat
    En ik opnieuw op Log in tik
    Dan ben ik ingelogd als student

  @issue=MOB-BUG-02
  Scenario: Zoeken zonder verbinding toont een melding in plaats van oude resultaten
    Gegeven ik bekijk de catalogus als gast
    Als het toestel offline gaat
    En ik in de catalogus zoek naar "de offlinecursus"
    Dan zie ik in de catalogus de foutmelding "No connection. Check your network and try again."
