# language: nl
@M1 @auth @author_Rube_Stifter
Functionaliteit: M1 - Inloggen met mijn QAcademy-account
  Als gebruiker wil ik inloggen met mijn account en terechtkomen op het scherm dat bij mijn rol
  past: een student op Catalog, een instructor op My courses, met een passende titel en menu.

  @smoke
  Scenario: Een student komt op Catalog met het studentenmenu
    Gegeven de app staat op het loginscherm
    Als ik inlog als "student"
    Dan is de titel van het scherm "Catalog"
    En bevat het menu exact de tabs "Catalog, My courses, Progress, Profile"
    En toont het profiel de gebruikersnaam van "student" met de rol "Student"

  Scenario: Een instructor komt op My courses met het instructormenu
    Gegeven de app staat op het loginscherm
    Als ik inlog als "instructor"
    Dan is de titel van het scherm "My courses"
    En bevat het menu exact de tabs "My courses, Profile"
    En toont het profiel de gebruikersnaam van "instructor" met de rol "Instructor"

  Scenario: De gebruikersnaam is niet hoofdlettergevoelig (Keycloak)
    Gegeven de app staat op het loginscherm
    Als ik inlog als "student" met de gebruikersnaam in hoofdletters
    Dan is de titel van het scherm "Catalog"
