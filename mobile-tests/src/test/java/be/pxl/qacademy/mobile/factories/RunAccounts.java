package be.pxl.qacademy.mobile.factories;

import be.pxl.qacademy.mobile.api.QAcademyApi;
import be.pxl.qacademy.mobile.config.Account;
import be.pxl.qacademy.mobile.config.Config;
import be.pxl.qacademy.mobile.config.TestUser;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Eigen accounts per run (via de admin-API), zodat lijsten in de app enkel data van deze run
 * tonen. De vaste accounts (student.fresh, instructor.test) hebben honderden inschrijvingen en
 * cursussen van eerdere runs: daarin kan je een eigen item niet betrouwbaar terugvinden en een
 * lege toestand ("You have no subscriptions yet.") nooit testen.
 * <p>
 * Elke run maakt per alias één account aan (lazy) met het wachtwoord uit QA_PASSWORD. Na de run
 * worden ze uitgeschakeld (de API kent geen delete).
 */
public final class RunAccounts {

    private static final QAcademyApi API = new QAcademyApi();
    private static final Map<String, Account> ACCOUNTS = new ConcurrentHashMap<>();

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(RunAccounts::disableAll));
    }

    private RunAccounts() {
    }

    /**
     * Alias uit Gherkin: "student", "student 1".."student 9", "instructor", "instructor 2",
     * "admin" (vaste admin), "vaste student" (student.fresh), "vaste instructor" (instructor.test).
     */
    public static Account byAlias(String alias) {
        String a = alias.trim().toLowerCase(Locale.ROOT);
        switch (a) {
            case "admin":
                return fixed(TestUser.ADMIN);
            case "vaste student":
                return fixed(TestUser.STUDENT_1);
            case "vaste instructor":
                return fixed(TestUser.INSTRUCTOR);
            case "student":
                a = "student 1";
                break;
            case "instructor":
                a = "instructor 1";
                break;
            default:
                break;
        }
        if (a.matches("student \\d")) {
            return create(a, TestUser.Role.STUDENT);
        }
        if (a.matches("instructor \\d")) {
            return create(a, TestUser.Role.INSTRUCTOR);
        }
        throw new IllegalArgumentException("Onbekend account: " + alias);
    }

    public static Account instructor() {
        return byAlias("instructor");
    }

    private static Account fixed(TestUser user) {
        return ACCOUNTS.computeIfAbsent("fixed:" + user.name(), k ->
                new Account(user.username(), user.role(), null, null));
    }

    private static Account create(String alias, TestUser.Role role) {
        return ACCOUNTS.computeIfAbsent(alias, k -> {
            String shortRole = role == TestUser.Role.STUDENT ? "stu" : "ins";
            String number = alias.replaceAll("\\D", "");
            String username = "qa-" + shortRole + number + "-" + RunId.value();
            String first = role == TestUser.Role.STUDENT ? "Student" : "Instructor";
            String last = "QA" + number + " " + RunId.value();
            JsonNode created = API.createUser(username, username + "@qacademy.test", first, last,
                    Config.password(), role.name());
            String id = created.path("id").asText(null);
            Account account = new Account(username, role, first + " " + last, id);
            if (id == null || id.isBlank()) {
                // Sommige versies geven de nieuwe gebruiker pas na een eerste login terug.
                JsonNode found = API.findUserByEmail(username + "@qacademy.test");
                account = account.withUserId(found == null ? null : found.path("id").asText());
            }
            return account;
        });
    }

    private static void disableAll() {
        for (Map.Entry<String, Account> entry : ACCOUNTS.entrySet()) {
            if (entry.getKey().startsWith("fixed:") || entry.getValue().userId() == null) {
                continue;
            }
            try {
                API.disableUser(entry.getValue().userId());
            } catch (RuntimeException e) {
                System.err.println("[cleanup] kon " + entry.getValue().username() + " niet uitschakelen: " + e.getMessage());
            }
        }
    }
}
