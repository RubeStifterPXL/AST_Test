# language: nl
@M15 @student @author_Flor_Martens
Functionaliteit: M15 - Inschrijven voor een gratis cursus
  Als student wil ik me inschrijven voor een gratis cursus.

  @smoke
  Scenario: Subscribe bevestigt meteen, de knop verdwijnt en de cursus staat onder My courses
    Gegeven er is een gepubliceerde cursus "de gratis cursus" met 1 module
    En ik ben ingelogd als "student"
    Als ik het detail van "de gratis cursus" open
    En ik op Subscribe tik
    Dan zie ik de melding "You are subscribed."
    En toont het detail "Your subscription: Confirmed"
    En is de Subscribe-knop verdwenen
    En staat "de gratis cursus" onder My courses met status "Confirmed"
    En heeft "student" volgens de API 1 inschrijving voor "de gratis cursus"
