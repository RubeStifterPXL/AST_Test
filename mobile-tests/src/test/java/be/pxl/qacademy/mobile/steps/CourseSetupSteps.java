package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.factories.CourseBuilder;
import be.pxl.qacademy.mobile.factories.TestCourse;
import be.pxl.qacademy.mobile.support.TestContext;
import io.cucumber.java.nl.Gegeven;

import java.time.Duration;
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

    static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    static Duration parseStart(String text) {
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
