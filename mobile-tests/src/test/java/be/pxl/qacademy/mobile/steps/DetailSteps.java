package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.factories.TestCourse;
import be.pxl.qacademy.mobile.screens.CatalogScreen;
import be.pxl.qacademy.mobile.screens.CourseDetailScreen;
import be.pxl.qacademy.mobile.support.DriverManager;
import be.pxl.qacademy.mobile.support.TestContext;
import be.pxl.qacademy.mobile.support.Waits;
import io.cucumber.java.nl.Als;
import io.cucumber.java.nl.Dan;

import java.time.ZoneOffset;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/** Cursusdetail openen en gedeelde detailstappen (M5, M13, en gebruikt door M11, M15-M17, E2E). De M11-details staan in CourseDetailInfoSteps. */
public class DetailSteps {

    private final TestContext context;
    private final CatalogScreen catalog = new CatalogScreen();
    private final CourseDetailScreen detail = new CourseDetailScreen();

    public DetailSteps(TestContext context) {
        this.context = context;
    }

    /** Zoekt de cursus op haar unieke titel (eigen data) en opent het detail. */
    @Als("ik het detail van {string} open")
    public void openDetail(String name) {
        TestCourse course = context.course(name);
        if (!catalog.isListed(course.slug())) {
            catalog.searchFor(course.title());
            // Wacht op het zoekresultaat i.p.v. meteen te scrollen. Komt de eerste (ongefilterde)
            // lading van de catalogus pas na de zoekactie binnen, dan overschrijft die het resultaat
            // (gezien in CI, M15): dan één keer opnieuw zoeken. Zoeken zelf wordt getest in M9.
            if (!Waits.appears(CatalogScreen.card(course.slug()), java.time.Duration.ofSeconds(10))) {
                System.out.println("[catalog] zoekresultaat niet getoond, opnieuw zoeken: " + course.title());
                catalog.searchFor(course.title());
            }
        }
        catalog.openCourse(course.slug());
        detail.waitUntilLoaded();
    }

    @Als("ik op {string} tik")
    public void tapLabel(String label) {
        Waits.click(Waits.text(label));
    }

    @Dan("zie ik het detail van {string}")
    public void seeDetailOf(String name) {
        Waits.textEquals(Waits.id("detail-title"), context.course(name).title());
    }

    @Dan("zie ik de titel en de {int} modules van {string}")
    public void titleAndModules(int count, String name) {
        TestCourse course = context.course(name);
        assertThat(detail.waitForCourse().courseTitle()).isEqualTo(course.title());
        assertThat(detail.modules()).hasSize(count);
        for (int i = 0; i < count; i++) {
            assertThat(detail.modules().get(i)).isEqualTo((i + 1) + ". " + course.moduleTitles().get(i));
        }
    }

    @Dan("zie ik de knop {string}")
    public void seeButton(String label) {
        Waits.visible(Waits.text(label));
    }

    @Dan("zie ik geen knop {string}")
    public void noButton(String label) {
        assertThat(Waits.isPresent(Waits.text(label))).as("knop '" + label + "'").isFalse();
    }

    @Dan("zie ik de foutmelding {string}")
    public void detailError(String expected) {
        Waits.textEquals(Waits.id("detail-error"), expected);
    }

    @Dan("is er een Retry-knop")
    public void retryButton() {
        assertThat(detail.retryShown()).isTrue();
    }

    @Als("ik op Retry tik")
    public void tapRetry() {
        if (detail.retryShown()) {
            detail.retry();
        } else {
            catalog.retry();
        }
    }

    /** Exacte tekst op het detailscherm, bv. "Minimum age: 16" of "Your subscription: Confirmed". */
    @Dan("toont het detail {string}")
    public void showsText(String expected) {
        Waits.visible(Waits.text(expected));
    }

    static ZoneOffset deviceOffset() {
        Object time = DriverManager.driver().executeScript("mobile: getDeviceTime", Map.of("format", "Z"));
        Matcher m = Pattern.compile("([+-])(\\d{2}):?(\\d{2})").matcher(String.valueOf(time));
        if (!m.find()) {
            throw new IllegalStateException("Kan de tijdzone van het toestel niet lezen: " + time);
        }
        int sign = m.group(1).equals("-") ? -1 : 1;
        return ZoneOffset.ofHoursMinutes(sign * Integer.parseInt(m.group(2)), sign * Integer.parseInt(m.group(3)));
    }
}
