# language: nl
@E2E @e2e @author_Team
Functionaliteit: E2E - Levenscyclus van een cursus in de app
  Volledig scenario over twee rollen: inschrijven, aanwezigheid, resultaat en certificaat.
  Enkel het aanmaken van de cursus (admin-taak, die rol gebruikt de app niet) gebeurt via de API.
  Dekt M15, M17 (HARD_CAP), M21, M22, M27 en M28 in één doorlopend verhaal.

  Scenario: Van inschrijving tot certificaat, met een geslaagde en een niet-geslaagde student
    Gegeven er is een gepubliceerde cursus "de E2E-cursus" met:
      | beleid   | HARD_CAP           |
      | plaatsen | 2                  |
      | modules  | Testontwerp, Appium |
    # Inschrijven in de app: twee studenten, de derde kan niet meer
    En ik ben ingelogd als "student 8"
    Als ik het detail van "de E2E-cursus" open
    En ik op Subscribe tik
    Dan zie ik de melding "You are subscribed."
    Als ik uitlog en inlog als "student 9"
    En ik het detail van "de E2E-cursus" open
    En ik op Subscribe tik
    Dan zie ik de melding "You are subscribed."
    Als ik uitlog en inlog als "student 3"
    En ik het detail van "de E2E-cursus" open
    En ik op Subscribe tik
    Dan zie ik de melding "Course has reached capacity"
    # Instructor: deelnemers, aanwezigheid en resultaten
    Als ik uitlog en inlog als "instructor"
    En ik de deelnemers van "de E2E-cursus" open
    Dan staan "student 8" en "student 9" in de roster met status "Confirmed", zonder e-mailadres
    Als ik de aanwezigheden van "de E2E-cursus" open
    En ik "Present" kies voor "student 8"
    En ik "Present" kies voor "student 9"
    En ik de aanwezigheden bewaar
    Dan zie ik de melding "Attendance saved for 2 student(s)"
    Als ik de resultaten van "de E2E-cursus" open
    En ik voor "student 8" score "82" als geslaagd bewaar
    Dan zie ik de melding "Result saved."
    Als ik voor "student 9" score "41" als niet geslaagd bewaar
    Dan zie ik de melding "Result saved."
    # De geslaagde student
    Als ik uitlog en inlog als "student 8"
    Dan ziet de student bij "de E2E-cursus" de aanwezigheid "Present"
    En ziet de student bij "de E2E-cursus" het resultaat "Score: 82" en "Passed"
    En ziet de student een certificaat voor "de E2E-cursus" met score 82, de modules en de instructor
    Als de student het certificaat van "de E2E-cursus" downloadt
    Dan meldt de app "Saved:" met de bestandsnaam en het aantal bytes
    En is het bewaarde bestand een geldige PDF met de cursustitel, de modules, de instructor en score 82
    # De niet-geslaagde student
    Als ik uitlog en inlog als "student 9"
    Dan ziet de student bij "de E2E-cursus" het resultaat "Score: 41" en "Not passed"
    En ziet de student geen certificaat voor "de E2E-cursus"
