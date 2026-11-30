package be.pxl.qacademy.mobile.config;

/**
 * Een account waarmee een test inlogt (in de app) of setup doet (via de API).
 *
 * @param username    Keycloak-gebruikersnaam
 * @param role        STUDENT, INSTRUCTOR of ADMIN
 * @param displayName voornaam + achternaam zoals de app ze toont
 * @param userId      id in de QAcademy-database (null tot gekend)
 */
public record Account(String username, TestUser.Role role, String displayName, String userId) {

    /** Het wachtwoord komt altijd uit QA_PASSWORD, nooit uit de code. */
    public String password() {
        return Config.password();
    }

    public Account withUserId(String id) {
        return new Account(username, role, displayName, id);
    }
}
