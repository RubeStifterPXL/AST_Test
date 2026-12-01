# language: nl
@M17 @student @author_Flor_Martens
Functionaliteit: M17 - Inschrijven voor een volle cursus
  Een cursus is vol als het aantal Confirmed-inschrijvingen het maximum bereikt.

  Scenario: HARD_CAP weigert de inschrijving en er komt geen inschrijving bij
    Gegeven er is een gepubliceerde cursus "de volle cursus" met:
      | beleid   | HARD_CAP |
      | plaatsen | 1        |
    En "student 2" is via de API ingeschreven voor "de volle cursus"
    En ik ben ingelogd als "student"
    Als ik het detail van "de volle cursus" open
    En ik op Subscribe tik
    Dan zie ik de melding "Course has reached capacity"
    En heeft "student" volgens de API 0 inschrijvingen voor "de volle cursus"
    En staat "de volle cursus" niet onder My courses

  Scenario: WAITLIST zet de student op de wachtlijst
    Gegeven er is een gepubliceerde cursus "de wachtlijstcursus" met:
      | beleid   | WAITLIST |
      | plaatsen | 1        |
    En "student 2" is via de API ingeschreven voor "de wachtlijstcursus"
    En ik ben ingelogd als "student"
    Als ik het detail van "de wachtlijstcursus" open
    En ik op Subscribe tik
    Dan zie ik de melding "The course is full: you are on the waitlist."
    En staat "de wachtlijstcursus" onder My courses met status "On waitlist"

  Scenario: Een vrijgekomen plaats in een gratis cursus gaat naar de wachtende: Confirmed
    Gegeven er is een gepubliceerde cursus "de wachtlijstcursus" met:
      | beleid   | WAITLIST |
      | plaatsen | 1        |
    En "student 2" is via de API ingeschreven voor "de wachtlijstcursus"
    En "student" is via de API ingeschreven voor "de wachtlijstcursus"
    En ik ben ingelogd als "student"
    Als "student 2" via de API annuleert voor "de wachtlijstcursus"
    En ik My courses herlaad
    Dan staat "de wachtlijstcursus" onder My courses met status "Confirmed"

  Scenario: Een vrijgekomen plaats in een betaalde cursus gaat naar de wachtende: Payment pending
    Gegeven er is een gepubliceerde cursus "de betaalde wachtlijstcursus" met:
      | prijs    | 30.00    |
      | beleid   | WAITLIST |
      | plaatsen | 1        |
    En "student 2" is via de API ingeschreven en betaald voor "de betaalde wachtlijstcursus"
    En "student" is via de API ingeschreven voor "de betaalde wachtlijstcursus"
    En ik ben ingelogd als "student"
    Als "student 2" via de API annuleert voor "de betaalde wachtlijstcursus"
    En ik My courses herlaad
    Dan staat "de betaalde wachtlijstcursus" onder My courses met status "Payment pending"

  @issue=MOB-BUG-03
  Scenario: De langst wachtende krijgt de vrijgekomen plaats, niet de laatst gekomene
    Gegeven er is een gepubliceerde cursus "de wachtlijstcursus" met:
      | beleid   | WAITLIST |
      | plaatsen | 1        |
    En "student 3" is via de API ingeschreven voor "de wachtlijstcursus"
    En "student" is via de API ingeschreven voor "de wachtlijstcursus"
    En "student 2" is via de API ingeschreven voor "de wachtlijstcursus"
    En ik ben ingelogd als "student"
    Als "student 3" via de API annuleert voor "de wachtlijstcursus"
    En ik My courses herlaad
    Dan staat "de wachtlijstcursus" onder My courses met status "Confirmed"
