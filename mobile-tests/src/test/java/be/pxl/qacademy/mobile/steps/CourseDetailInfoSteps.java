package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.screens.CourseDetailScreen;
import be.pxl.qacademy.mobile.support.TestContext;
import io.cucumber.java.nl.Dan;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** M11: alle info op het cursusdetail (titel, prijs, datums, locatie, capaciteit, leeftijd, beschrijving, modules). */
public class CourseDetailInfoSteps {

    private static final DateTimeFormatter APP_DATE = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH);

    private final TestContext context;
    private final CourseDetailScreen detail = new CourseDetailScreen();

    public CourseDetailInfoSteps(TestContext context) {
        this.context = context;
    }

    // ---------- detail ----------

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
        ZoneOffset offset = DetailSteps.deviceOffset();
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
}
