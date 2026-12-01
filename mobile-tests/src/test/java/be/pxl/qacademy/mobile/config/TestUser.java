package be.pxl.qacademy.mobile.config;

import java.util.Locale;

/**
 * De vaste testgebruikers uit de opdracht. De username kan overschreven worden met een
 * omgevingsvariabele (bv. USER_STUDENT_1), het wachtwoord komt altijd uit QA_PASSWORD.
 * In Gherkin verwijzen we naar een gebruiker met zijn alias, bv. "student 1" of "instructor".
 */
public enum TestUser {
    ADMIN("USER_ADMIN", "admin.test", Role.ADMIN, "admin"),
    INSTRUCTOR("USER_INSTRUCTOR", "instructor.test", Role.INSTRUCTOR, "instructor"),
    STUDENT_1("USER_STUDENT_1", "student.fresh", Role.STUDENT, "student 1"),
    STUDENT_2("USER_STUDENT_2", "student.second", Role.STUDENT, "student 2"),
    STUDENT_3("USER_STUDENT_3", "student.third", Role.STUDENT, "student 3");

    public enum Role { ADMIN, INSTRUCTOR, STUDENT }

    private final String envKey;
    private final String defaultUsername;
    private final Role role;
    private final String alias;

    TestUser(String envKey, String defaultUsername, Role role, String alias) {
        this.envKey = envKey;
        this.defaultUsername = defaultUsername;
        this.role = role;
        this.alias = alias;
    }

    public String username() {
        return Config.get(envKey, defaultUsername);
    }

    public String password() {
        return Config.password();
    }

    /** Als account (zelfde gebruikersnaam en rol). */
    public Account account() {
        return new Account(username(), role, null, null);
    }

    public Role role() {
        return role;
    }

    /** "student" is een afkorting voor "student 1". */
    public static TestUser byAlias(String alias) {
        String normalized = alias.trim().toLowerCase(Locale.ROOT);
        if (normalized.equals("student")) {
            return STUDENT_1;
        }
        for (TestUser user : values()) {
            if (user.alias.equals(normalized)) {
                return user;
            }
        }
        throw new IllegalArgumentException("Onbekende testgebruiker: " + alias);
    }
}
