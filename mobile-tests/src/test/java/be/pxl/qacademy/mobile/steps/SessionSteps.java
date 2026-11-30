package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.config.Account;
import be.pxl.qacademy.mobile.config.TestUser;
import be.pxl.qacademy.mobile.factories.RunAccounts;
import be.pxl.qacademy.mobile.screens.LoginScreen;
import be.pxl.qacademy.mobile.screens.NavBar;
import be.pxl.qacademy.mobile.screens.ProfileScreen;
import be.pxl.qacademy.mobile.support.TestContext;
import be.pxl.qacademy.mobile.support.Waits;
import io.cucumber.java.nl.Als;
import io.cucumber.java.nl.Dan;
import io.cucumber.java.nl.Gegeven;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Sessie: inloggen als helper, uitloggen, menu, profiel, algemene meldingen. */
public class SessionSteps {

    private final TestContext context;
    private final LoginScreen login = new LoginScreen();
    private final NavBar nav = new NavBar();
    private final ProfileScreen profile = new ProfileScreen();

    public SessionSteps(TestContext context) {
        this.context = context;
    }

    /** Login-helper: van het loginscherm (bekende begintoestand) tot het startscherm van de rol. */
    @Gegeven("ik ben ingelogd als {string}")
    public void loggedInAs(String alias) {
        Account account = RunAccounts.byAlias(alias);
        context.currentUser(account);
        login.waitUntilShown().logIn(account.username(), account.password());
        nav.waitUntilShown();
    }

    @Als("ik uitlog en inlog als {string}")
    public void switchUser(String alias) {
        logOut();
        loggedInAs(alias);
    }

    @Als("ik uitlog")
    public void logOut() {
        nav.openProfile();
        profile.waitUntilShown().logOut();
        login.waitUntilShown();
    }

    @Dan("ben ik ingelogd als student")
    public void loggedInAsStudent() {
        nav.waitUntilShown();
        assertThat(nav.tabLabels()).contains("Progress");
    }

    @Dan("bevat het menu exact de tabs {string}")
    public void menuTabs(String tabs) {
        List<String> expected = Arrays.stream(tabs.split(",")).map(String::trim).toList();
        assertThat(nav.tabLabels()).containsExactlyElementsOf(expected);
    }

    @Dan("toont het profiel de gebruikersnaam van {string} met de rol {string}")
    public void profileShows(String alias, String role) {
        Account account = RunAccounts.byAlias(alias);
        nav.openProfile();
        profile.waitUntilShown();
        assertThat(profile.username()).isEqualToIgnoringCase(account.username());
        assertThat(profile.role()).isEqualTo(role);
    }

    /** Tijdelijke meldingen (snackbar/toast) en vaste teksten: de tekst moet verschijnen. */
    @Dan("zie ik de melding {string}")
    public void message(String expected) {
        Waits.visible(Waits.textContains(expected));
    }

    @Dan("zie ik {string}")
    public void seeText(String expected) {
        Waits.visible(Waits.text(expected));
    }

    /** Om de alias "student 1" ook als vaste testgebruiker te kunnen gebruiken (M2). */
    static TestUser fixed(String alias) {
        return TestUser.byAlias(alias);
    }
}
