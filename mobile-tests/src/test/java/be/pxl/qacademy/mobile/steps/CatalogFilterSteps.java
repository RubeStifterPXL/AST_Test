package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.factories.CourseBuilder;
import be.pxl.qacademy.mobile.factories.TestCourse;
import be.pxl.qacademy.mobile.screens.CatalogScreen;
import be.pxl.qacademy.mobile.support.DriverManager;
import be.pxl.qacademy.mobile.support.TestContext;
import be.pxl.qacademy.mobile.support.Waits;
import io.cucumber.java.nl.Als;
import io.cucumber.java.nl.Dan;
import io.cucumber.java.nl.Gegeven;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** M10: filteren op gratis, upcoming, maximumprijs en leeftijd, met reset en ongeldige waarden. */
public class CatalogFilterSteps {

    private final TestContext context;
    private final CatalogSteps catalogSteps;
    private final CatalogBrowseSteps browseSteps;
    private final CatalogScreen catalog = new CatalogScreen();

    public CatalogFilterSteps(TestContext context, CatalogSteps catalogSteps, CatalogBrowseSteps browseSteps) {
        this.context = context;
        this.catalogSteps = catalogSteps;
        this.browseSteps = browseSteps;
    }

    // ---------- testdata ----------

    /** Tabel met kolommen naam, prijs, minimumleeftijd, start ("over N dagen" / "N dagen geleden"). */
    @Gegeven("deze gepubliceerde cursussen met het label {string}:")
    public void publishedCoursesTable(String label, List<Map<String, String>> rows) {
        for (Map<String, String> row : rows) {
            String name = row.get("naam");
            CourseBuilder builder = context.newCourse().titled(label + " " + name);
            String price = CourseSetupSteps.blankToNull(row.get("prijs"));
            builder.price(price);
            String minAge = CourseSetupSteps.blankToNull(row.get("minimumleeftijd"));
            builder.minAge(minAge == null ? null : Integer.valueOf(minAge));
            builder.startsIn(CourseSetupSteps.parseStart(row.getOrDefault("start", "over 30 dagen")));
            TestCourse course = builder.create();
            context.remember(name, course);
            context.addToGroup(label, course);
        }
    }

    // ---------- filters ----------

    @Gegeven("ik zoek in de catalogus als gast op het label {string}")
    public void guestSearchesLabel(String label) {
        catalogSteps.openAsGuest();
        browseSteps.searchLabel(label);
    }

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
