package be.pxl.qacademy.mobile.steps;

import be.pxl.qacademy.mobile.config.Account;
import be.pxl.qacademy.mobile.factories.RunAccounts;
import be.pxl.qacademy.mobile.factories.TestCourse;
import be.pxl.qacademy.mobile.screens.CourseDetailScreen;
import be.pxl.qacademy.mobile.screens.MyCoursesScreen;
import be.pxl.qacademy.mobile.screens.NavBar;
import be.pxl.qacademy.mobile.screens.PaymentScreen;
import be.pxl.qacademy.mobile.screens.ProgressScreen;
import be.pxl.qacademy.mobile.support.Device;
import be.pxl.qacademy.mobile.support.TestContext;
import be.pxl.qacademy.mobile.support.Waits;
import com.fasterxml.jackson.databind.JsonNode;
import io.cucumber.java.nl.Als;
import io.cucumber.java.nl.Dan;
import io.cucumber.java.nl.En;
import io.cucumber.java.nl.Gegeven;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/** Student: inschrijven, betalen, wachtlijst, My courses, Progress en certificaat. */
public class StudentSteps {

    private static final DateTimeFormatter APP_DATE = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH);

    private final TestContext context;
    private final NavBar nav = new NavBar();
    private final CourseDetailScreen detail = new CourseDetailScreen();
    private final PaymentScreen payment = new PaymentScreen();
    private final MyCoursesScreen myCourses = new MyCoursesScreen();
    private final ProgressScreen progress = new ProgressScreen();
    private String lastSavedMessage;

    public StudentSteps(TestContext context) {
        this.context = context;
    }

    // ---------- setup via de API ----------

    @Gegeven("{string} is via de API ingeschreven voor {string}")
    @Als("{string} via de API ingeschreven wordt voor {string}")
    public void subscribedViaApi(String alias, String course) {
        context.api().subscribe(RunAccounts.byAlias(alias), context.course(course).id());
    }

    @Gegeven("{string} is via de API ingeschreven voor {string} zonder te betalen")
    public void subscribedWithoutPaying(String alias, String course) {
        subscribedViaApi(alias, course);
    }

    @Gegeven("{string} is via de API ingeschreven en betaald voor {string}")
    public void subscribedAndPaid(String alias, String course) {
        Account student = RunAccounts.byAlias(alias);
        JsonNode sub = context.api().subscribe(student, context.course(course).id());
        context.api().payExternal(student, sub.path("id").asText());
    }

    @Als("{string} via de API annuleert voor {string}")
    public void cancelViaApi(String alias, String course) {
        Account student = RunAccounts.byAlias(alias);
        JsonNode sub = context.api().mySubscriptionFor(student, context.course(course).id());
        assertThat(sub).as("actieve inschrijving van " + alias).isNotNull();
        context.api().cancelSubscription(student, sub.path("id").asText());
    }

    // ---------- inschrijven ----------

    @Als("ik op Subscribe tik")
    public void tapSubscribe() {
        Waits.click(Waits.id("detail-subscribe"));
    }

    @Dan("is de Subscribe-knop verdwenen")
    public void subscribeGone() {
        Waits.gone(Waits.id("detail-subscribe"));
    }

    @Dan("heeft {string} volgens de API {int} inschrijving(en) voor {string}")
    public void apiCount(String alias, int expected, String course) {
        assertThat(context.api().subscriptionCount(RunAccounts.byAlias(alias), context.course(course).id()))
                .isEqualTo(expected);
    }

    // ---------- betalen ----------

    @Dan("zie ik het betaalscherm met de titel van {string} en het bedrag {string}")
    public void paymentScreen(String course, String amount) {
        payment.waitUntilShown();
        assertThat(payment.courseTitle()).isEqualTo(context.course(course).title());
        assertThat(payment.amount()).isEqualTo(amount);
    }

    @Als("ik betaal met Card")
    public void payCard() {
        payment.waitUntilShown().payWithCard();
    }

    @Als("ik betaal met de wallet")
    public void payWallet() {
        payment.waitUntilShown().payWithWallet();
    }

    @Dan("zie ik een foutmelding over het saldo")
    public void walletError() {
        Waits.visible(Waits.textContains("alance"));
    }

    @Als("ik onder My courses op Pay tik bij {string}")
    public void tapPay(String course) {
        openMyCourses();
        myCourses.tapPay(context.course(course).slug());
    }

    @Dan("is er geen Pay-knop meer bij {string}")
    public void noPay(String course) {
        assertThat(myCourses.payButtonShown(context.course(course).slug())).isFalse();
    }

    // ---------- My courses ----------

    @Als("ik My courses open")
    public void openMyCourses() {
        nav.openMyCourses();
        myCourses.waitUntilLoaded();
    }

    @Als("ik My courses herlaad")
    public void reloadMyCourses() {
        nav.openCatalog();
        openMyCourses();
    }

    @Als("ik de lijst naar beneden sleep om te vernieuwen")
    public void pullToRefresh() {
        myCourses.pullToRefresh();
        myCourses.waitUntilLoaded();
    }

    @Dan("staat {string} onder My courses met status {string}")
    public void statusInMyCourses(String course, String status) {
        String slug = context.course(course).slug();
        if (!Waits.isPresent(Waits.id("subscriptions-list")) && !myCourses.isEmptyStateShown()) {
            openMyCourses();
        } else if (!Waits.isPresent(Waits.id("subscriptions-list"))) {
            openMyCourses();
        }
        myCourses.scrollToSubscription(slug);
        myCourses.waitForStatus(slug, status);
    }

    @Dan("staat {string} niet onder My courses")
    public void notInMyCourses(String course) {
        if (!Waits.isPresent(Waits.id("subscriptions-list")) && !myCourses.isEmptyStateShown()) {
            openMyCourses();
        }
        if (myCourses.isEmptyStateShown()) {
            return;
        }
        assertThat(myCourses.hasSubscription(context.course(course).slug())).isFalse();
    }

    @Dan("toont My courses bij {string} de prijs {string} en de startdatum")
    public void priceAndDate(String course, String price) {
        TestCourse c = context.course(course);
        String start = APP_DATE.format(context.api().courseDates(c.id()).get("start").atOffset(DetailSteps.deviceOffset()));
        assertThat(myCourses.priceAndDateOf(c.slug())).isEqualTo(price + "  -  " + start);
    }

    // ---------- Progress ----------

    @Dan("ziet de student bij {string} de aanwezigheid {string}")
    public void attendance(String course, String status) {
        nav.openProgress();
        assertThat(progress.openAttendance().attendanceStatus(context.course(course).id())).isEqualTo(status);
    }

    @Dan("ziet de student bij {string} het resultaat {string} en {string}")
    public void result(String course, String score, String passed) {
        nav.openProgress();
        progress.openResults();
        String id = context.course(course).id();
        assertThat(progress.resultScore(id)).isEqualTo(score);
        assertThat(progress.resultPassed(id)).isEqualTo(passed);
    }

    @Dan("ziet de student een certificaat voor {string} met score {int}, de modules en de instructor")
    public void certificate(String course, int score) {
        TestCourse c = context.course(course);
        nav.openProgress();
        progress.openCertificates();
        assertThat(progress.certificateNumber(c.id())).startsWith("Certificate ");
        assertThat(progress.certificateScore(c.id())).isEqualTo("Score: " + score);
        assertThat(progress.certificateModules(c.id())).isEqualTo("Modules: " + String.join(", ", c.moduleTitles()));
        assertThat(progress.certificateInstructors(c.id())).contains(RunAccounts.instructor().displayName());
    }

    @Dan("ziet de student geen certificaat voor {string}")
    public void noCertificate(String course) {
        nav.openProgress();
        progress.openCertificates();
        assertThat(progress.hasCertificate(context.course(course).id())).isFalse();
    }

    @Als("de student het certificaat van {string} downloadt")
    public void download(String course) {
        progress.downloadCertificate(context.course(course).id());
    }

    @Dan("meldt de app {string} met de bestandsnaam en het aantal bytes")
    public void savedMessage(String prefix) {
        lastSavedMessage = Waits.visible(Waits.textContains(prefix)).getText();
        assertThat(lastSavedMessage).matches("Saved: .+ \\(\\d+ bytes\\)");
    }

    /**
     * Haalt het bewaarde bestand van het toestel (pad/naam uit de melding) en leest de PDF.
     * Een geldig PDF-bestand begint met %PDF en PDFBox kan het openen.
     */
    @En("is het bewaarde bestand een geldige PDF met de cursustitel, de modules, de instructor en score {int}")
    public void validPdf(int score) throws IOException {
        Matcher m = Pattern.compile("Saved: (.+) \\((\\d+) bytes\\)").matcher(lastSavedMessage);
        assertThat(m.matches()).isTrue();
        String fileName = m.group(1).trim();
        long size = Long.parseLong(m.group(2));
        byte[] pdf = pullSavedFile(fileName);
        assertThat(pdf).hasSize((int) size);
        assertThat(new String(pdf, 0, 4)).isEqualTo("%PDF");
        TestCourse c = context.course("de E2E-cursus");
        try (PDDocument doc = Loader.loadPDF(pdf)) {
            String text = new PDFTextStripper().getText(doc).replaceAll("\\s+", " ");
            assertThat(text).contains(c.title());
            c.moduleTitles().forEach(module -> assertThat(text).contains(module));
            assertThat(text).contains(RunAccounts.instructor().displayName());
            assertThat(text).contains(String.valueOf(score));
        }
    }

    /** Zoekt het bestand op de gebruikelijke plaatsen (Downloads of de app-map). */
    private static byte[] pullSavedFile(String fileName) {
        String name = fileName.contains("/") ? fileName.substring(fileName.lastIndexOf('/') + 1) : fileName;
        String[] candidates = fileName.startsWith("/") ? new String[]{fileName} : new String[]{
                "/sdcard/Download/" + name,
                "/storage/emulated/0/Download/" + name,
                "/sdcard/Android/data/be.qacademy.mobile/files/Download/" + name,
                "/sdcard/Android/data/be.qacademy.mobile/files/" + name,
                "/data/data/be.qacademy.mobile/files/" + name};
        RuntimeException last = null;
        for (String path : candidates) {
            try {
                return Device.pullFile(path);
            } catch (RuntimeException e) {
                last = e;
            }
        }
        throw new AssertionError("Bewaard bestand niet gevonden op het toestel: " + fileName, last);
    }
}
