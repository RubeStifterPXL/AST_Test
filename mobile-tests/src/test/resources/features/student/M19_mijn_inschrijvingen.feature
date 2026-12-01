# language: nl
@M19 @student @gesture @author_Gijs_Colson
Functionaliteit: M19 - Mijn inschrijvingen zien (pull-to-refresh)
  Als student wil ik mijn inschrijvingen zien: titel, status, prijs en datum. Naar beneden slepen
  (pull-to-refresh) herlaadt de lijst; zonder inschrijvingen staat er een duidelijke melding.

  Scenario: Zonder inschrijvingen staat er een melding
    Gegeven ik ben ingelogd als "student 4"
    Als ik My courses open
    Dan zie ik "You have no subscriptions yet."

  Scenario: Elke inschrijving toont titel, status, prijs en datum
    Gegeven er is een gepubliceerde cursus "de lijstcursus" met:
      | prijs | 12.50 |
    En "student 5" is via de API ingeschreven voor "de lijstcursus"
    En ik ben ingelogd als "student 5"
    Als ik My courses open
    Dan staat "de lijstcursus" onder My courses met status "Payment pending"
    En toont My courses bij "de lijstcursus" de prijs "€12.50" en de startdatum

  Scenario: Pull-to-refresh toont een inschrijving die intussen (via de API) gemaakt werd
    Gegeven er is een gepubliceerde cursus "de eerste cursus" met 1 module
    En er is een gepubliceerde cursus "de nieuwe cursus" met 1 module
    En "student 6" is via de API ingeschreven voor "de eerste cursus"
    En ik ben ingelogd als "student 6"
    En ik My courses open
    En staat "de nieuwe cursus" niet onder My courses
    Als "student 6" via de API ingeschreven wordt voor "de nieuwe cursus"
    En ik de lijst naar beneden sleep om te vernieuwen
    Dan staat "de nieuwe cursus" onder My courses met status "Confirmed"

  Scenario: Pull-to-refresh toont een gewijzigde status
    Gegeven er is een gepubliceerde cursus "de te annuleren cursus" met 1 module
    En "student 7" is via de API ingeschreven voor "de te annuleren cursus"
    En ik ben ingelogd als "student 7"
    En ik My courses open
    En staat "de te annuleren cursus" onder My courses met status "Confirmed"
    Als "student 7" via de API annuleert voor "de te annuleren cursus"
    En ik de lijst naar beneden sleep om te vernieuwen
    Dan staat "de te annuleren cursus" onder My courses met status "Cancelled"
