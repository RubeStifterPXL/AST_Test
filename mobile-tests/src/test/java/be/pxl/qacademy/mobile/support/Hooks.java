package be.pxl.qacademy.mobile.support;

import be.pxl.qacademy.mobile.config.Config;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.ScreenOrientation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Begin- en eindtoestand van elk scenario.
 * <ul>
 *   <li>Voor: netwerk aan, staand scherm, app gewist en opnieuw gestart (loginscherm).</li>
 *   <li>Na (ook bij falen): bij falen screenshot + page source (in het Cucumber-rapport én in
 *       target/artifacts), netwerk altijd terug aan, staand scherm, testdata opruimen.</li>
 * </ul>
 */
public class Hooks {

    /** Na een reset start de app altijd op het loginscherm; dit veld bewijst dat de UI bereikbaar is. */
    private static final org.openqa.selenium.By LOGIN_USERNAME = Waits.id("login-username");
    /** Alleen voor validatie in CI: forceer één keer het herstelpad (UI_RECOVERY_SELFTEST=true). */
    private static boolean selfTestDone = !"true".equalsIgnoreCase(System.getenv("UI_RECOVERY_SELFTEST"));

    private final TestContext context;

    public Hooks(TestContext context) {
        this.context = context;
    }

    @Before(order = 0)
    public void knownStartState() {
        Device.goOnline();
        Device.rotate(ScreenOrientation.PORTRAIT);
        Device.dismissSystemDialogs();
        DriverManager.resetApp();
        Device.dismissSystemDialogs();
        ensureUiReachable();
    }

    /**
     * Controleert VOOR de eerste stap dat de app bereikbaar is. Op een trage CI-runner kan de
     * emulator-UI hangen (UiAutomator2: "Timed out ... waiting for the root AccessibilityNodeInfo"),
     * waarna elk scenario faalt op "login-username niet zichtbaar" zonder dat de app iets fout doet.
     * Dan: nieuwe Appium-sessie (herstart de UiAutomator2-server), app opnieuw resetten en nog één
     * keer kijken. Dit gebeurt vóór het scenario begint, dus een echte bug in een stap kan hier
     * nooit groen worden; lukt ook het herstel niet, dan faalt het scenario met een duidelijke
     * infrastructuurmelding.
     */
    private static void ensureUiReachable() {
        boolean forced = !selfTestDone;
        selfTestDone = true;
        if (!forced && Waits.appears(LOGIN_USERNAME, Duration.ofSeconds(30))) {
            return;
        }
        System.out.println("[device] loginscherm onbereikbaar na reset" + (forced ? " (selftest)" : "")
                + ", herstel: nieuwe Appium-sessie + app-reset");
        DriverManager.restartSession();
        Device.dismissSystemDialogs();
        DriverManager.resetApp();
        Device.dismissSystemDialogs();
        if (!Waits.appears(LOGIN_USERNAME, Duration.ofSeconds(60))) {
            throw new IllegalStateException("Emulator-UI onbereikbaar, ook na herstel van de Appium-sessie "
                    + "(infrastructuur, geen app-bug)");
        }
        System.out.println("[device] herstel gelukt, loginscherm zichtbaar");
    }

    @After(order = 100)
    public void captureFailure(Scenario scenario) {
        if (!scenario.isFailed()) {
            return;
        }
        String name = scenario.getName().replaceAll("[^A-Za-z0-9-]+", "_");
        try {
            byte[] png = DriverManager.driver().getScreenshotAs(OutputType.BYTES);
            String source = DriverManager.driver().getPageSource();
            scenario.attach(png, "image/png", "screenshot");
            scenario.attach(source, "text/xml", "page source");
            Path dir = Config.artifactsDir();
            Files.createDirectories(dir);
            Files.write(dir.resolve(name + ".png"), png);
            Files.writeString(dir.resolve(name + ".xml"), source, StandardCharsets.UTF_8);
            if ("true".equalsIgnoreCase(System.getenv("DUMP_UI"))) {
                System.out.println(UiDump.compact(name, source));
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[artifacts] kon screenshot/page source niet bewaren: " + e.getMessage());
        }
    }

    /** Netwerk ALTIJD terug aan, anders sleept één falende netwerktest alle volgende mee. */
    @After(order = 50)
    public void restoreDevice() {
        try {
            Device.goOnline();
        } catch (RuntimeException e) {
            System.err.println("[network] kon netwerk niet terug aanzetten: " + e.getMessage());
        }
        try {
            Device.rotate(ScreenOrientation.PORTRAIT);
        } catch (RuntimeException e) {
            System.err.println("[rotate] " + e.getMessage());
        }
    }

    @After(order = 10)
    public void cleanUpTestData() {
        context.tracker().cleanUp();
    }
}
