package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.screens.CatalogScreen;
import be.pxl.qacademy.mobile.screens.LoginScreen;
import be.pxl.qacademy.mobile.support.TestContext;
import be.pxl.qacademy.mobile.support.Waits;
import io.cucumber.java.nl.Als;
import io.cucumber.java.nl.Dan;
import io.cucumber.java.nl.Gegeven;
import io.cucumber.java.nl.En;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Catalogus: als gast openen, zoeken op een cursus en foutmeldingen (M1, M5, M13).
 * Bladeren, zoeken op label en filteren staan in CatalogBrowseSteps (M8), CatalogSearchSteps (M9)
 * en CatalogFilterSteps (M10).
 */
public class CatalogSteps {

    private final TestContext context;
    private final CatalogScreen catalog = new CatalogScreen();

    public CatalogSteps(TestContext context) {
        this.context = context;
    }

    // ---------- openen ----------

    @Als("ik de catalogus open als gast")
    public void openAsGuest() {
        new LoginScreen().waitUntilShown().browseAsGuest();
        catalog.waitUntilLoaded();
    }

    @Gegeven("ik bekijk de catalogus als gast")
    public void viewAsGuest() {
        openAsGuest();
    }

    @Gegeven("ik zoek {string} in de catalogus als gast")
    public void guestSearchesCourse(String name) {
        openAsGuest();
        searchCourse(name);
    }

    @Dan("is de titel van het scherm {string}")
    public void screenTitle(String expected) {
        catalog.waitForTitle(expected);
    }

    @Dan("staat er bovenaan een Log in-knop")
    public void guestLoginButton() {
        assertThat(catalog.guestLoginShown()).as("Log in-knop in de titelbalk").isTrue();
    }

    // ---------- zoeken ----------

    @Als("ik in de catalogus zoek naar {string}")
    public void searchCourse(String name) {
        catalog.searchFor(context.course(name).title());
    }

    @En("vind ik {string} via de zoekfunctie")
    public void findViaSearch(String name) {
        searchCourse(name);
        catalog.waitUntilListed(context.course(name).slug());
    }

    // ---------- foutmeldingen ----------

    @Dan("zie ik in de catalogus de foutmelding {string}")
    public void catalogError(String expected) {
        Waits.textEquals(Waits.id("catalog-error"), expected);
    }
}
