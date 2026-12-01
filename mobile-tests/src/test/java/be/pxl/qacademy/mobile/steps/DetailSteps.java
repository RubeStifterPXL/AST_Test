package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.factories.TestCourse;
import be.pxl.qacademy.mobile.screens.CatalogScreen;
import be.pxl.qacademy.mobile.screens.CourseDetailScreen;
import be.pxl.qacademy.mobile.support.DriverManager;
import be.pxl.qacademy.mobile.support.TestContext;
import be.pxl.qacademy.mobile.support.Waits;
import io.cucumber.java.nl.Als;
import io.cucumber.java.nl.Dan;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/** Cursusdetail (M5, M11, M13, M14). */
public class DetailSteps {

    private static final DateTimeFormatter APP_DATE = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH);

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

    @Dan("zie ik het detail van die cursus")
    public void seeDetailOfThatCourse() {
        seeDetailOf("die cursus");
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

    // ---------- M11 ----------

    @Dan("toont het detail de titel van {string}")
    public void showsTitle(String name) {
        assertThat(detail.waitForCourse().courseTitle()).isEqualTo(context.course(name).title());
    }

    @Dan("toont het detail de prijs {string}")
    public void showsPrice(String expected) {
        assertThat(detail.price()).isEqualTo(expected);
    }

    /**
     * De app toont datums in de tijdzone van het toestel. We vragen de offset op aan het toestel
     * (niet aan de testmachine) en rekenen de verwachte tekst zelf uit.
     */
    @Dan("toont het detail de start- en einddatum van {string} in de tijdzone van het toestel")
    public void showsDates(String name) {
        Map<String, Instant> dates = context.api().courseDates(context.course(name).id());
        ZoneOffset offset = deviceOffset();
        String expected = APP_DATE.format(dates.get("start").atOffset(offset)) + " - "
                + APP_DATE.format(dates.get("end").atOffset(offset));
        assertThat(detail.dates()).isEqualTo(expected);
    }

    @Dan("toont het detail de locatie van {string}")
    public void showsLocation(String name) {
        assertThat(detail.location()).isEqualTo("Location: " + context.course(name).locationName());
    }

    @Dan("toont het detail de capaciteit {string}")
    public void showsCapacity(String expected) {
        assertThat(detail.capacity()).isEqualTo(expected);
    }

    /** Exacte tekst op het detailscherm, bv. "Minimum age: 16" of "Your subscription: Confirmed". */
    @Dan("toont het detail {string}")
    public void showsText(String expected) {
        Waits.visible(Waits.text(expected));
    }

    @Dan("toont het detail geen minimumleeftijd")
    public void noMinAge() {
        assertThat(detail.minAgeShown()).isFalse();
    }

    @Dan("toont het detail de beschrijving {string}")
    public void showsDescription(String expected) {
        assertThat(detail.description()).isEqualTo(expected);
    }

    @Dan("toont het detail de modules {} in die volgorde")
    public void showsModules(String quotedList) {
        String[] expected = Arrays.stream(quotedList.split(",")).map(s -> s.trim().replaceAll("^\"|\"$", "")).toArray(String[]::new);
        assertThat(detail.modules()).containsExactly(expected);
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
