package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.factories.RunId;
import be.pxl.qacademy.mobile.factories.TestCourse;
import be.pxl.qacademy.mobile.screens.CatalogScreen;
import be.pxl.qacademy.mobile.support.TestContext;
import io.cucumber.java.nl.Als;
import io.cucumber.java.nl.Dan;
import io.cucumber.java.nl.Gegeven;

import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** M9: zoeken op tekst (hoofdletters, toetsenbordtoets, geen resultaat). */
public class CatalogSearchSteps {

    private final TestContext context;
    private final CatalogScreen catalog = new CatalogScreen();

    public CatalogSearchSteps(TestContext context) {
        this.context = context;
    }

    // ---------- testdata ----------

    @Gegeven("er is een gepubliceerde cursus {string} met het label {string}")
    public void publishedCourseWithLabel(String name, String label) {
        TestCourse course = context.newCourse().titled(label).withModule("Intro", "Kennismaking").create();
        context.remember(name, course);
        context.addToGroup(label, course);
    }

    // ---------- zoeken ----------

    @Als("ik in de catalogus zoek op het label {string} in hoofdletters")
    public void searchLabelUpper(String label) {
        catalog.searchFor(TestContext.searchTermFor(label).toUpperCase(Locale.ROOT));
        catalog.waitUntilLoaded();
    }

    @Als("ik met de toetsenbordtoets zoek op het label {string}")
    public void searchWithKeyboard(String label) {
        catalog.searchWithKeyboard(TestContext.searchTermFor(label));
        catalog.waitUntilLoaded();
    }

    @Als("ik in de catalogus zoek op een unieke tekst die nergens voorkomt")
    public void searchNothing() {
        catalog.searchFor("geen-cursus-" + RunId.next());
        catalog.waitUntilLoaded();
    }

    @Dan("staat {string} in de lijst")
    public void listed(String name) {
        catalog.waitUntilListed(context.course(name).slug());
    }

    @Dan("staat {string} niet in de lijst")
    public void notListed(String name) {
        assertThat(catalog.collectAllSlugs()).doesNotContain(context.course(name).slug());
    }
}
