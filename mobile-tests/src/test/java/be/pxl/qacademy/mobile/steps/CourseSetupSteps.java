package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.factories.CourseBuilder;
import be.pxl.qacademy.mobile.factories.TestCourse;
import be.pxl.qacademy.mobile.support.TestContext;
import io.cucumber.java.nl.Gegeven;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Testdata via de API (toegestaan door de opdracht). Elke cursus is uniek voor deze run en wordt
 * na het scenario opgeruimd (zie Hooks / TestDataTracker). Geen afhankelijkheid van seed-data.
 */
public class CourseSetupSteps {

    private final TestContext context;

    public CourseSetupSteps(TestContext context) {
        this.context = context;
    }

    @Gegeven("er is een gepubliceerde cursus {string} met {int} module(s)")
    public void publishedCourseWithModules(String name, int moduleCount) {
        CourseBuilder builder = context.newCourse().titled(label(name));
        for (int i = 1; i <= moduleCount; i++) {
            builder.withModule("Module " + i, "Beschrijving van module " + i);
        }
        context.remember(name, builder.create());
    }

    @Gegeven("er is een gepubliceerde cursus {string} met het label {string}")
    public void publishedCourseWithLabel(String name, String label) {
        TestCourse course = context.newCourse().titled(label).withModule("Intro", "Kennismaking").create();
        context.remember(name, course);
        context.addToGroup(label, course);
    }

    @Gegeven("er zijn {int} gepubliceerde cursussen met het label {string}")
    public void manyPublishedCourses(int count, String label) {
        for (int i = 1; i <= count; i++) {
            TestCourse course = context.newCourse().titled(label + " " + String.format("%02d", i)).create();
            context.addToGroup(label, course);
            context.remember(label + " " + i, course);
        }
    }

    /** Tabel met kolommen naam, prijs, minimumleeftijd, start ("over N dagen" / "N dagen geleden"). */
    @Gegeven("deze gepubliceerde cursussen met het label {string}:")
    public void publishedCoursesTable(String label, List<Map<String, String>> rows) {
        for (Map<String, String> row : rows) {
            String name = row.get("naam");
            CourseBuilder builder = context.newCourse().titled(label + " " + name);
            String price = blankToNull(row.get("prijs"));
            builder.price(price);
            String minAge = blankToNull(row.get("minimumleeftijd"));
            builder.minAge(minAge == null ? null : Integer.valueOf(minAge));
            builder.startsIn(parseStart(row.getOrDefault("start", "over 30 dagen")));
            TestCourse course = builder.create();
            context.remember(name, course);
            context.addToGroup(label, course);
        }
    }

    /** Sleutel-waardetabel: prijs, beleid, plaatsen, minimumleeftijd, beschrijving, modules. */
    @Gegeven("er is een gepubliceerde cursus {string} met:")
    public void publishedCourseWith(String name, Map<String, String> fields) {
        CourseBuilder builder = context.newCourse().titled(label(name));
        builder.price(blankToNull(fields.get("prijs")));
        if ("WAITLIST".equalsIgnoreCase(fields.get("beleid"))) {
            builder.waitlist();
        } else {
            builder.hardCap();
        }
        if (fields.containsKey("plaatsen")) {
            builder.maxSubscribers(Integer.parseInt(fields.get("plaatsen").trim()));
        }
        String minAge = blankToNull(fields.get("minimumleeftijd"));
        builder.minAge(minAge == null ? null : Integer.valueOf(minAge));
        if (fields.containsKey("beschrijving")) {
            builder.description(fields.get("beschrijving"));
        }
        if (fields.containsKey("modules")) {
            for (String module : fields.get("modules").split(",")) {
                builder.withModule(module.trim(), "Module " + module.trim());
            }
        }
        context.remember(name, builder.create());
    }

    static String label(String name) {
        return name.replaceFirst("^(de|het) ", "").trim();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static Duration parseStart(String text) {
        Matcher future = Pattern.compile("over (\\d+) dag(en)?").matcher(text.trim());
        if (future.matches()) {
            return Duration.ofDays(Long.parseLong(future.group(1)));
        }
        Matcher past = Pattern.compile("(\\d+) dag(en)? geleden").matcher(text.trim());
        if (past.matches()) {
            return Duration.ofDays(-Long.parseLong(past.group(1)));
        }
        throw new IllegalArgumentException("Onbekende start: " + text);
    }
}
