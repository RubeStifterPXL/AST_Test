package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Waits;
import org.openqa.selenium.By;

import static be.pxl.qacademy.mobile.support.Waits.id;

/** Loginscherm (start van de app na een reset). */
public class LoginScreen extends BaseScreen {

    private static final By TITLE = id("login-title");
    private static final By USERNAME = id("login-username");
    private static final By PASSWORD = id("login-password");
    private static final By PASSWORD_TOGGLE = id("login-password-toggle");
    private static final By SUBMIT = id("login-submit");
    private static final By GUEST = id("login-guest");
    private static final By VERSION = id("login-version");
    private static final By ERROR = id("login-error");

    public LoginScreen waitUntilShown() {
        Waits.visible(USERNAME);
        return this;
    }

    public boolean isShown() {
        return Waits.isPresent(USERNAME) && Waits.isPresent(SUBMIT);
    }

    public void logIn(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        submit();
    }

    public void enterUsername(String username) {
        Waits.type(USERNAME, username);
    }

    public void enterPassword(String password) {
        Waits.type(PASSWORD, password);
    }

    public void submit() {
        Waits.click(SUBMIT);
    }

    public void browseAsGuest() {
        Waits.click(GUEST);
    }

    public void togglePasswordVisibility() {
        Waits.click(PASSWORD_TOGGLE);
    }

    /** "Show password" of "Hide password". */
    public String passwordToggleLabel() {
        return Waits.visible(PASSWORD_TOGGLE).findElement(By.className("android.widget.TextView")).getText();
    }

    /** Wat er in het wachtwoordveld staat (verborgen tekst geeft puntjes of lege tekst terug). */
    public String passwordFieldText() {
        return Waits.visible(PASSWORD).getText();
    }

    /** Verborgen wachtwoord: Android toont enkel puntjes (•) in plaats van de ingetypte tekst. */
    public boolean passwordIsMasked() {
        String text = passwordFieldText();
        return !text.isEmpty() && text.chars().allMatch(c -> c == '•');
    }

    public String errorMessage() {
        return Waits.textOf(ERROR);
    }

    public String version() {
        return Waits.textOf(VERSION);
    }

    public String heading() {
        return Waits.textOf(TITLE);
    }
}
