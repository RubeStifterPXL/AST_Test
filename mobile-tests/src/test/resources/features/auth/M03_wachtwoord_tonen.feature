# language: nl
@M3 @auth @author_Rube_Stifter
Functionaliteit: M3 - Wachtwoord tijdelijk tonen
  Als gebruiker wil ik mijn wachtwoord tijdelijk kunnen tonen,
  zodat ik tikfouten zie voor ik inlog.

  Scenario: De knop wisselt tussen tonen en verbergen en de tekst blijft behouden
    Gegeven de app staat op het loginscherm
    Als ik "geheim-123" typ in het wachtwoordveld
    Dan is het wachtwoord verborgen
    En de wachtwoordknop heet "Show password"
    Als ik op de wachtwoordknop tik
    Dan staat er "geheim-123" in het wachtwoordveld
    En de wachtwoordknop heet "Hide password"
    Als ik op de wachtwoordknop tik
    Dan is het wachtwoord verborgen
    En de wachtwoordknop heet "Show password"
    Als ik op de wachtwoordknop tik
    Dan staat er "geheim-123" in het wachtwoordveld

  Scenario: Tekst die je typt terwijl het wachtwoord zichtbaar is, blijft behouden na verbergen
    Gegeven de app staat op het loginscherm
    Als ik op de wachtwoordknop tik
    En ik "abc" typ in het wachtwoordveld
    En ik op de wachtwoordknop tik
    En ik op de wachtwoordknop tik
    Dan staat er "abc" in het wachtwoordveld
