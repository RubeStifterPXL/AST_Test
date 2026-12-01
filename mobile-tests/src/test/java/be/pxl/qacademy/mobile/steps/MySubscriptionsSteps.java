package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.factories.TestCourse;
import be.pxl.qacademy.mobile.screens.MyCoursesScreen;
import be.pxl.qacademy.mobile.support.TestContext;
import io.cucumber.java.nl.Als;
import io.cucumber.java.nl.Dan;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** M19: mijn inschrijvingen (pull-to-refresh, prijs en startdatum per inschrijving). */
public class MySubscriptionsSteps {

    private static final DateTimeFormatter APP_DATE = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH);

    private final TestContext context;
    private final MyCoursesScreen myCourses = new MyCoursesScreen();

    public MySubscriptionsSteps(TestContext context) {
        this.context = context;
    }

    // ---------- My courses ----------

    @Als("ik de lijst naar beneden sleep om te vernieuwen")
    public void pullToRefresh() {
        myCourses.pullToRefresh();
        myCourses.waitUntilLoaded();
    }

    @Dan("toont My courses bij {string} de prijs {string} en de startdatum")
    public void priceAndDate(String course, String price) {
        TestCourse c = context.course(course);
        String start = APP_DATE.format(context.api().courseDates(c.id()).get("start").atOffset(DetailSteps.deviceOffset()));
        assertThat(myCourses.priceAndDateOf(c.slug())).isEqualTo(price + "  -  " + start);
    }
}
