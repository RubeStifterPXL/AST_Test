# language: nl
@M16 @student @author_Flor_Martens
Functionaliteit: M16 - Inschrijven voor een betaalde cursus en betalen
  Als student wil ik me inschrijven voor een betaalde cursus en betalen.

  Achtergrond:
    Gegeven er is een gepubliceerde cursus "de betaalde cursus" met:
      | prijs   | 25.00 |
      | modules | Intro |

  Scenario: Betalen met Card bevestigt de inschrijving
    Gegeven ik ben ingelogd als "student"
    Als ik het detail van "de betaalde cursus" open
    En ik op Subscribe tik
    Dan zie ik het betaalscherm met de titel van "de betaalde cursus" en het bedrag "€25.00"
    Als ik betaal met Card
    Dan zie ik de melding "Payment successful"
    En staat "de betaalde cursus" onder My courses met status "Confirmed"

  Scenario: Wallet met onvoldoende saldo geeft een fout en de betaling blijft open
    Gegeven ik ben ingelogd als "student"
    Als ik het detail van "de betaalde cursus" open
    En ik op Subscribe tik
    En ik betaal met de wallet
    Dan zie ik een foutmelding over het saldo
    En staat "de betaalde cursus" onder My courses met status "Payment pending"

  Scenario: Een openstaande betaling kan later via Pay afgerond worden
    Gegeven "student" is via de API ingeschreven voor "de betaalde cursus" zonder te betalen
    En ik ben ingelogd als "student"
    Als ik onder My courses op Pay tik bij "de betaalde cursus"
    Dan zie ik het betaalscherm met de titel van "de betaalde cursus" en het bedrag "€25.00"
    Als ik betaal met Card
    Dan zie ik de melding "Payment successful"
    En staat "de betaalde cursus" onder My courses met status "Confirmed"
    En is er geen Pay-knop meer bij "de betaalde cursus"
