package be.pxl.qacademy.mobile.screens;

import be.pxl.qacademy.mobile.support.Waits;
import org.openqa.selenium.By;

import static be.pxl.qacademy.mobile.support.Waits.id;

/** Profiel: naam, gebruikersnaam, rol, resterende tokentijd, versie, server, uitloggen. */
public class ProfileScreen extends BaseScreen {

    private static final By NAME = id("profile-name");
    private static final By USERNAME = id("profile-username");
    private static final By ROLE = id("profile-role");
    private static final By TOKEN_EXPIRY = id("profile-token-expiry");
    private static final By VERSION = id("profile-version");
    private static final By SERVER = id("profile-server");
    private static final By LOGOUT = id("profile-logout");

    public ProfileScreen waitUntilShown() {
        Waits.visible(USERNAME);
        return this;
    }

    public String name() {
        return Waits.textOf(NAME);
    }

    public String username() {
        return Waits.textOf(USERNAME);
    }

    public String role() {
        return Waits.textOf(ROLE);
    }

    public String tokenExpiry() {
        return Waits.textOf(TOKEN_EXPIRY);
    }

    /** "Version 1.0.0" -> "1.0.0". */
    public String appVersion() {
        return Waits.textOf(VERSION).replace("Version", "").trim();
    }

    public String server() {
        return Waits.textOf(SERVER);
    }

    public void logOut() {
        Waits.click(LOGOUT);
    }
}
