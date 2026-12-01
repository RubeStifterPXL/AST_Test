package be.pxl.qacademy.mobile.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Centrale configuratie. Elke waarde komt uit (in deze volgorde): een omgevingsvariabele
 * (CI: GitHub secrets/variables), een systeemeigenschap (-D), een lokaal bestand
 * {@code mobile-tests/.env} (staat in .gitignore) of een veilige standaardwaarde (nooit voor
 * geheimen). Zo draait exact dezelfde code lokaal en in de pipeline.
 */
public final class Config {

    private static final Map<String, String> DOT_ENV = loadDotEnv();

    private Config() {
    }

    // ---------- SUT ----------

    public static String baseUrl() {
        return stripTrailingSlash(get("BASE_URL", "https://qacademyb.duckdns.org"));
    }

    public static String keycloakUrl() {
        return stripTrailingSlash(get("KEYCLOAK_URL", "https://qacademy-auth.duckdns.org"));
    }

    public static String realm() {
        return get("KEYCLOAK_REALM", "qacademy");
    }

    /** Client met "direct access grants", enkel gebruikt voor setup via de API. */
    public static String apiClientId() {
        return get("KEYCLOAK_API_CLIENT_ID", "qacademy-test-tools");
    }

    /** Wachtwoord van de testgebruikers: verplicht, nooit in de repository. */
    public static String password() {
        String value = get("QA_PASSWORD", null);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "QA_PASSWORD is niet gezet. Zet de omgevingsvariabele of maak mobile-tests/.env aan (zie .env.example).");
        }
        return value;
    }

    // ---------- Appium en toestel ----------

    public static String appiumUrl() {
        return get("APPIUM_URL", "http://127.0.0.1:4723");
    }

    /** Pad naar de APK; leeg = de app moet al geïnstalleerd zijn. */
    public static String apkPath() {
        return get("APK_PATH", "apk/qacademy-team2.apk");
    }

    public static String appPackage() {
        return get("APP_PACKAGE", "be.qacademy.mobile");
    }

    public static String appActivity() {
        return get("APP_ACTIVITY", ".MainActivity");
    }

    /** Leeg = het enige toestel dat adb ziet. */
    public static String deviceUdid() {
        return get("DEVICE_UDID", "");
    }

    /** Standaard wachttijd voor expliciete waits. */
    public static Duration timeout() {
        return Duration.ofSeconds(Long.parseLong(get("TIMEOUT_SECONDS", "20")));
    }

    public static Path artifactsDir() {
        return Path.of(get("ARTIFACTS_DIR", "target/artifacts"));
    }

    public static String get(String key, String defaultValue) {
        String env = System.getenv(key);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        String prop = System.getProperty(key);
        if (prop != null && !prop.isBlank()) {
            return prop.trim();
        }
        String fromFile = DOT_ENV.get(key);
        if (fromFile != null && !fromFile.isBlank()) {
            return fromFile.trim();
        }
        return defaultValue;
    }

    private static String stripTrailingSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    private static Map<String, String> loadDotEnv() {
        Map<String, String> values = new HashMap<>();
        for (Path candidate : List.of(Path.of(".env"), Path.of("mobile-tests", ".env"))) {
            if (!Files.isRegularFile(candidate)) {
                continue;
            }
            try {
                for (String line : Files.readAllLines(candidate)) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("#") || !trimmed.contains("=")) {
                        continue;
                    }
                    int eq = trimmed.indexOf('=');
                    String value = trimmed.substring(eq + 1).trim();
                    if (value.length() >= 2 && (value.startsWith("\"") && value.endsWith("\"")
                            || value.startsWith("'") && value.endsWith("'"))) {
                        value = value.substring(1, value.length() - 1);
                    }
                    values.put(trimmed.substring(0, eq).trim(), value);
                }
            } catch (IOException e) {
                throw new IllegalStateException("Kan " + candidate + " niet lezen", e);
            }
            break;
        }
        return values;
    }
}
