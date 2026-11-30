# language: nl
@M2 @auth @author_Rube_Stifter
Functionaliteit: M2 - Duidelijke fout bij ongeldige gegevens
  Als gebruiker wil ik een duidelijke fout bij ongeldige gegevens,
  zodat ik weet waarom ik niet binnen kan.

  Scenario: Verkeerd wachtwoord geeft een foutmelding en ik blijf op het loginscherm
    Gegeven de app staat op het loginscherm
    Als ik inlog als "student 1" met een verkeerd wachtwoord
    Dan zie ik de loginfout "Invalid username or password"
    En ik blijf op het loginscherm

  Scenario: Onbekende gebruiker geeft dezelfde foutmelding
    Gegeven de app staat op het loginscherm
    Als ik inlog met gebruikersnaam "bestaat.niet.qa" en een verkeerd wachtwoord
    Dan zie ik de loginfout "Invalid username or password"
    En ik blijf op het loginscherm

  Abstract Scenario: Lege velden worden niet naar de server gestuurd (<geval>)
    Gegeven de app staat op het loginscherm
    En het toestel is offline
    Als ik inlog met gebruikersnaam "<gebruikersnaam>" en wachtwoord "<wachtwoord>"
    Dan zie ik de loginfout "Enter your username and password"
    En ik blijf op het loginscherm

    Voorbeelden:
      | geval                | gebruikersnaam | wachtwoord |
      | beide leeg           |                |            |
      | wachtwoord leeg      | student.fresh  |            |
      | gebruikersnaam leeg  |                | iets       |
