# language: nl
@M27 @instructor @author_Flor_Martens
Functionaliteit: M27 - Aanwezigheid registreren
  Als instructor wil ik per bevestigde student Present / Absent / Excused registreren.

  Achtergrond:
    Gegeven er is een gepubliceerde cursus "de lescursus" gegeven door "instructor"
    En "student" is via de API ingeschreven voor "de lescursus"
    En "student 2" is via de API ingeschreven voor "de lescursus"

  Scenario: Aanwezigheid bewaren, de student ziet ze en opnieuw openen toont wat bewaard is
    Gegeven ik ben ingelogd als "instructor"
    Als ik de aanwezigheden van "de lescursus" open
    En ik "Present" kies voor "student"
    En ik "Excused" kies voor "student 2"
    En ik de aanwezigheden bewaar
    Dan zie ik de melding "Attendance saved for 2 student(s)"
    En bewaart de API "PRESENT" voor "student" en "EXCUSED" voor "student 2" in "de lescursus"
    Als ik de aanwezigheden van "de lescursus" opnieuw open
    Dan is "Present" gekozen voor "student"
    En is "Excused" gekozen voor "student 2"
    Als ik uitlog en inlog als "student"
    Dan ziet de student bij "de lescursus" de aanwezigheid "Present"

  Scenario: Bewaren zonder keuze geeft een fout en bewaart niets
    Gegeven ik ben ingelogd als "instructor"
    Als ik de aanwezigheden van "de lescursus" open
    En ik de aanwezigheden bewaar
    Dan zie ik een foutmelding en geen "Attendance saved"
    En bewaart de API geen aanwezigheden voor "de lescursus"
