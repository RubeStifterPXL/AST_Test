package be.pxl.qacademy.mobile.api;

import be.pxl.qacademy.mobile.config.Config;
import be.pxl.qacademy.mobile.config.Account;
import be.pxl.qacademy.mobile.config.TestUser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Dunne HTTP-client voor testsetup en -opruiming via de REST API (toegestaan door de opdracht).
 * Haalt per testgebruiker een token op bij Keycloak (password grant) en houdt het bij tot net
 * voor het verloopt. Asserties over het gedrag van de app gebeuren in de app, niet hier.
 */
public final class ApiClient {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final ApiClient INSTANCE = new ApiClient();

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
    private final Map<String, Token> tokens = new HashMap<>();

    private record Token(String value, Instant expiresAt) {
    }

    private ApiClient() {
    }

    public static ApiClient get() {
        return INSTANCE;
    }

    public String token(TestUser user) {
        return token(user.account());
    }

    public synchronized String token(Account user) {
        Token cached = tokens.get(user.username());
        if (cached != null && Instant.now().isBefore(cached.expiresAt().minusSeconds(30))) {
            return cached.value();
        }
        String url = Config.keycloakUrl() + "/realms/" + Config.realm() + "/protocol/openid-connect/token";
        String form = Map.of(
                        "grant_type", "password",
                        "client_id", Config.apiClientId(),
                        "username", user.username(),
                        "password", user.password())
                .entrySet().stream()
                .map(e -> e.getKey() + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();
        Response response = execute("POST token " + user.username(), request);
        if (response.status() != 200) {
            throw new IllegalStateException("Token ophalen mislukt voor " + user.username()
                    + ": HTTP " + response.status() + " " + response.text());
        }
        JsonNode body = response.json();
        Token token = new Token(body.get("access_token").asText(),
                Instant.now().plusSeconds(body.path("expires_in").asLong(300)));
        tokens.put(user.username(), token);
        return token.value();
    }

    public Response get(TestUser user, String path) {
        return send("GET", user.account(), path, null);
    }

    public Response get(Account user, String path) {
        return send("GET", user, path, null);
    }

    public Response post(TestUser user, String path, Object body) {
        return send("POST", user.account(), path, body);
    }

    public Response post(Account user, String path, Object body) {
        return send("POST", user, path, body);
    }

    public Response put(TestUser user, String path, Object body) {
        return send("PUT", user.account(), path, body);
    }

    public Response put(Account user, String path, Object body) {
        return send("PUT", user, path, body);
    }

    public Response delete(TestUser user, String path) {
        return send("DELETE", user.account(), path, null);
    }

    public Response delete(Account user, String path) {
        return send("DELETE", user, path, null);
    }

    /** Zonder token (publieke endpoints). */
    public Response getAnonymous(String path) {
        return send("GET", null, path, null);
    }

    private Response send(String method, Account user, String path, Object body) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(Config.baseUrl() + path))
                .timeout(Duration.ofSeconds(30))
                .header("Accept", "application/json");
        if (user != null) {
            builder.header("Authorization", "Bearer " + token(user));
        }
        HttpRequest.BodyPublisher publisher = HttpRequest.BodyPublishers.noBody();
        if (body != null) {
            try {
                publisher = HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body));
                builder.header("Content-Type", "application/json");
            } catch (Exception e) {
                throw new IllegalArgumentException("Kan body niet serialiseren", e);
            }
        }
        return execute(method + " " + path, builder.method(method, publisher).build());
    }

    private Response execute(String label, HttpRequest request) {
        try {
            HttpResponse<byte[]> response = http.send(request, HttpResponse.BodyHandlers.ofByteArray());
            return new Response(label, response.statusCode(), response.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(label + " onderbroken", e);
        } catch (Exception e) {
            throw new IllegalStateException(label + " mislukt: " + e.getMessage(), e);
        }
    }

    static JsonNode parse(String text) {
        try {
            return text == null || text.isBlank() ? JSON.nullNode() : JSON.readTree(text);
        } catch (Exception e) {
            throw new IllegalStateException("Geen geldige JSON: " + text, e);
        }
    }

    /** Antwoord van de API, met hulp om een verwachte status af te dwingen. */
    public record Response(String request, int status, byte[] bytes) {

        public String text() {
            return bytes == null ? "" : new String(bytes, StandardCharsets.UTF_8);
        }

        public JsonNode json() {
            return parse(text());
        }

        public boolean ok() {
            return status >= 200 && status < 300;
        }

        /** Voor setup: faalt luid met de echte fout, zodat een setupfout nooit als SUT-bug oogt. */
        public Response expectOk() {
            if (!ok()) {
                throw new IllegalStateException("Setup-request mislukt: " + request + " -> HTTP " + status + " " + text());
            }
            return this;
        }
    }
}
