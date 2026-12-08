package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.config.Account;
import be.pxl.qacademy.mobile.config.TestUser;
import be.pxl.qacademy.mobile.factories.RunAccounts;
import be.pxl.qacademy.mobile.screens.LoginScreen;
import be.pxl.qacademy.mobile.support.TestContext;
import be.pxl.qacademy.mobile.support.Waits;
import io.cucumber.java.nl.Als;
import io.cucumber.java.nl.Dan;
import io.cucumber.java.nl.Gegeven;

import static org.assertj.core.api.Assertions.assertThat;

/** Loginscherm: inloggen, fouten, wachtwoord tonen. */
public class LoginSteps {

    /** Een duidelijk fout wachtwoord (geen echt wachtwoord, enkel voor negatieve tests). */
    static final String WRONG_PASSWORD = "fout-wachtwoord-qa-123";

    private final TestContext context;
    private final LoginScreen login = new LoginScreen();

    public LoginSteps(TestContext context) {
        this.context = context;
    }

    @Gegeven("de app staat op het loginscherm")
    public void appOnLoginScreen() {
        login.waitUntilShown();
    }

    /** Inloggen via het loginscherm (UI). Het wachtwoord komt uit QA_PASSWORD. */
    @Als("ik inlog als {string}")
    public void logInAs(String alias) {
        Account account = RunAccounts.byAlias(alias);
        context.currentUser(account);
        login.waitUntilShown();
        login.logIn(account.username(), account.password());
    }

    @Als("ik inlog als {string} met de gebruikersnaam in hoofdletters")
    public void logInUpperCase(String alias) {
        Account account = RunAccounts.byAlias(alias);
        context.currentUser(account);
        login.waitUntilShown();
        login.logIn(account.username().toUpperCase(java.util.Locale.ROOT), account.password());
    }

    @Als("ik inlog als {string} met een verkeerd wachtwoord")
    public void logInWithWrongPassword(String alias) {
        login.logIn(TestUser.byAlias(alias).username(), WRONG_PASSWORD);
    }

    @Als("ik inlog met gebruikersnaam {string} en een verkeerd wachtwoord")
    public void logInUnknownUser(String username) {
        login.logIn(username, WRONG_PASSWORD);
    }

    @Als("ik inlog met gebruikersnaam {string} en wachtwoord {string}")
    public void logInWith(String username, String password) {
        login.logIn(username, password);
    }

    @Als("ik opnieuw op Log in tik")
    public void tapLogInAgain() {
        // Na het aanzetten van wifi/data duurt het op de emulator soms tientallen seconden voor er echt
        // verbinding is (op het loginscherm is er geen offline-balk om op te wachten). Zolang de app
        // "No connection" meldt, tikken we opnieuw, zoals een gebruiker zou doen. We stoppen pas als
        // de app ingelogd is (menu zichtbaar), niet zodra er even geen foutmelding staat: dat was
        // ook het geval terwijl een poging nog liep die daarna alsnog "No connection" gaf
        // (team02 run 48083859807, M13). Max. 60 s.
        login.submit();
        Waits.waiting(java.time.Duration.ofSeconds(60)).pollingEvery(java.time.Duration.ofSeconds(3))
                .withMessage("Inloggen lukt niet binnen 60 s nadat het toestel online is (blijft 'No connection' melden?)")
                .until(d -> {
                    if (!d.findElements(Waits.id("nav-profile")).isEmpty()) {
                        return true;
                    }
                    var error = d.findElements(Waits.id("login-error"));
                    if (!error.isEmpty() && error.get(0).getText().startsWith("No connection")
                            && !d.findElements(Waits.id("login-submit")).isEmpty()) {
                        login.submit();
                    }
                    return false;
                });
    }

    @Dan("zie ik de loginfout {string}")
    public void loginError(String expected) {
        Waits.textEquals(Waits.id("login-error"), expected);
    }

    @Dan("ik blijf op het loginscherm")
    public void staysOnLogin() {
        assertThat(login.isShown()).as("loginscherm nog zichtbaar").isTrue();
    }

    @Dan("sta ik op het loginscherm")
    public void onLoginScreen() {
        login.waitUntilShown();
    }

    @Als("ik {string} typ in het wachtwoordveld")
    public void typePassword(String text) {
        login.enterPassword(text);
    }

    @Als("ik op de wachtwoordknop tik")
    public void tapPasswordToggle() {
        login.togglePasswordVisibility();
    }

    @Dan("is het wachtwoord verborgen")
    public void passwordMasked() {
        Waits.until("wachtwoord verborgen (enkel puntjes)", login::passwordIsMasked);
    }

    @Dan("staat er {string} in het wachtwoordveld")
    public void passwordVisible(String expected) {
        Waits.until("wachtwoordveld toont '" + expected + "'", () -> expected.equals(login.passwordFieldText()));
    }

    @Dan("de wachtwoordknop heet {string}")
    public void toggleLabel(String expected) {
        Waits.until("wachtwoordknop heet '" + expected + "'", () -> expected.equals(login.passwordToggleLabel()));
    }
}
