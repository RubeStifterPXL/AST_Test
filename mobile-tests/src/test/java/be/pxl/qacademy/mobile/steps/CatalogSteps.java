package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.factories.RunId;
import be.pxl.qacademy.mobile.factories.TestCourse;
import be.pxl.qacademy.mobile.screens.CatalogScreen;
import be.pxl.qacademy.mobile.screens.LoginScreen;
import be.pxl.qacademy.mobile.support.DriverManager;
import be.pxl.qacademy.mobile.support.TestContext;
import be.pxl.qacademy.mobile.support.Waits;
import io.cucumber.java.nl.Als;
import io.cucumber.java.nl.Dan;
import io.cucumber.java.nl.Gegeven;
import io.cucumber.java.nl.En;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** Catalogus: gast, zoeken, filteren, bladeren. */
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

    @Gegeven("ik zoek in de catalogus als gast op het label {string}")
    public void guestSearchesLabel(String label) {
        openAsGuest();
        searchLabel(label);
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

    @Als("ik in de catalogus zoek op het label {string}")
    public void searchLabel(String label) {
        catalog.searchFor(TestContext.searchTermFor(label));
        catalog.waitUntilLoaded();
    }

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

    @Als("ik in de catalogus zoek naar {string}")
    public void searchCourse(String name) {
        catalog.searchFor(context.course(name).title());
    }

    @Als("ik in de catalogus zoek op een unieke tekst die nergens voorkomt")
    public void searchNothing() {
        catalog.searchFor("geen-cursus-" + RunId.next());
        catalog.waitUntilLoaded();
    }

    @En("vind ik {string} via de zoekfunctie")
    public void findViaSearch(String name) {
        searchCourse(name);
        catalog.waitUntilListed(context.course(name).slug());
    }

    @Dan("toont de catalogus {string}")
    public void resultCount(String expected) {
        Waits.textEquals(Waits.id("catalog-result-count"), expected);
    }

    @Dan("staat {string} in de lijst")
    public void listed(String name) {
        catalog.waitUntilListed(context.course(name).slug());
    }

    @Dan("staat {string} niet in de lijst")
    public void notListed(String name) {
        assertThat(catalog.collectAllSlugs()).doesNotContain(context.course(name).slug());
    }

    // ---------- bladeren (scroll-gebaar) ----------

    @Dan("staan er {int} cursussen in de lijst")
    public void cardsInList(int expected) {
        assertThat(catalog.collectSlugsWithoutLoadMore()).hasSize(expected);
    }

    @Als("ik naar beneden scrol en op Load more tik")
    public void scrollAndLoadMore() {
        catalog.loadMore();
    }

    @Als("ik twee keer Load more gebruik")
    public void loadMoreTwice() {
        catalog.loadMore();
        catalog.loadMore();
    }

    @Dan("staan er {int} verschillende cursussen in de lijst")
    public void distinctCards(int expected) {
        assertThat(catalog.collectSlugsWithoutLoadMore()).hasSize(expected).doesNotHaveDuplicates();
    }

    @Dan("zie ik {string} onderaan de lijst")
    public void endOfList(String text) {
        catalog.scrollToEnd();
        assertThat(catalog.isTextShown(text)).isTrue();
    }

    @Dan("is er geen Load more-knop meer")
    public void noLoadMore() {
        assertThat(catalog.loadMoreShown()).as("Load more-knop").isFalse();
    }

    @Dan("zijn alle {int} cursussen met het label {string} precies één keer getoond")
    public void allShownOnce(int count, String label) {
        List<String> expected = context.group(label).stream().map(TestCourse::slug).toList();
        assertThat(expected).hasSize(count);
        assertThat(catalog.collectSlugsWithoutLoadMore()).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Als("ik scrol tot de laatst aangemaakte cursus met het label {string} en ze open")
    public void scrollToLastAndOpen(String label) {
        List<TestCourse> group = context.group(label);
        TestCourse last = group.get(group.size() - 1);
        context.remember("die cursus", last);
        catalog.openCourse(last.slug());
    }

    // ---------- filters ----------

    @Als("ik de filter {string} aanzet en toepas")
    public void switchOnAndApply(String filter) {
        switchOn(filter);
        catalog.applyFilters();
        catalog.waitUntilLoaded();
    }

    @Als("ik de filter {string} aanzet")
    public void switchOn(String filter) {
        switch (filter) {
            case "Free courses only" -> catalog.setFreeOnly(true);
            case "Upcoming only" -> catalog.setUpcomingOnly(true);
            default -> throw new IllegalArgumentException("Onbekende filter: " + filter);
        }
    }

    @Als("ik de maximumprijs {string} invul en toepas")
    public void maxPrice(String value) {
        catalog.setMaxPrice(value);
        catalog.applyFilters();
        catalog.waitUntilLoaded();
    }

    @Als("ik de leeftijd {string} invul en toepas")
    public void age(String value) {
        catalog.setAge(value);
        catalog.applyFilters();
        catalog.waitUntilLoaded();
    }

    @Als("ik in het filterveld {string} de waarde {string} invul en toepas")
    public void fieldValue(String field, String value) {
        switch (field) {
            case "Age" -> catalog.setAge(value);
            case "Max price" -> catalog.setMaxPrice(value);
            default -> throw new IllegalArgumentException("Onbekend filterveld: " + field);
        }
        catalog.applyFilters();
        catalog.waitUntilLoaded();
    }

    @Als("ik de filters reset")
    public void reset() {
        catalog.resetFilters();
        catalog.waitUntilLoaded();
    }

    @Dan("staan alle filtervelden leeg en uit")
    public void filtersCleared() {
        assertThat(catalog.freeOnly()).as("Free courses only").isFalse();
        assertThat(catalog.upcomingOnly()).as("Upcoming only").isFalse();
        assertThat(catalog.maxPrice()).as("Max price").isEmpty();
        assertThat(catalog.age()).as("Age").isEmpty();
    }

    @Dan("staan exact deze cursussen met het label {string} in de lijst: {}")
    public void exactlyTheseListed(String label, String names) {
        List<String> expected = Arrays.stream(names.split(","))
                .map(String::trim).filter(s -> !s.isEmpty())
                .map(n -> context.course(n).slug()).toList();
        List<String> groupSlugs = context.group(label).stream().map(TestCourse::slug).toList();
        catalog.waitUntilIdle();
        if (!catalog.isEmptyStateShown() && !catalog.errorShown()) {
            assertThat(catalog.resultCount())
                    .as("lijst gefilterd op het label (teller: " + catalog.resultCountText() + ")")
                    .isLessThanOrEqualTo(40);
        }
        // De lijst kan na Apply/Reset nog even herladen: opnieuw verzamelen tot het klopt of de tijd op is.
        List<String>[] shown = new List[]{List.of()};
        try {
            Waits.until("cursussen met label " + label + " = " + names, () -> {
                shown[0] = catalog.collectAllSlugs().stream().filter(groupSlugs::contains).toList();
                return shown[0].size() == expected.size() && shown[0].containsAll(expected);
            });
        } catch (org.openqa.selenium.TimeoutException e) {
            // valt door naar de duidelijke AssertJ-melding hieronder
        }
        assertThat(shown[0]).containsExactlyInAnyOrderElementsOf(expected);
    }

    @Dan("zie ik in de catalogus de foutmelding {string}")
    public void catalogError(String expected) {
        Waits.textEquals(Waits.id("catalog-error"), expected);
    }

    @Dan("is er geen foutmelding in de catalogus")
    public void noCatalogError() {
        assertThat(catalog.errorShown()).as("foutmelding in de catalogus").isFalse();
    }

    @Dan("draait de app nog")
    public void appStillRunning() {
        assertThat(DriverManager.driver().queryAppState(be.pxl.qacademy.mobile.config.Config.appPackage()).toString())
                .isEqualTo("RUNNING_IN_FOREGROUND");
        catalog.waitForTitle(catalog.title());
    }
}
