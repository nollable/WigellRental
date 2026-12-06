package com.kson.rental.controllers;

import com.kson.rental.dao.BookingRepo;
import com.kson.rental.dao.UserRepo;
import com.kson.rental.entities.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integrationstester för /api/v1/users mot hela appen (riktig säkerhetskonfig) och H2.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerTest {

    private static final String PASSWORD = "secret123";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private BookingRepo bookingRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User admin;
    private User regular;

    @BeforeEach
    void setUp() {
        bookingRepo.deleteAll();
        userRepo.deleteAll();
        admin = saveUser("admin", "ROLE_ADMIN");
        regular = saveUser("kalle", "ROLE_USER");
    }

    private User saveUser(String username, String role) {
        return userRepo.save(new User("Förnamn", "Efternamn", username, "0701234567",
                username + "@example.com", passwordEncoder.encode(PASSWORD), 0, role));
    }

    private static String newUserJson(String username, String role) {
        String roleField = role == null ? "" : ", \"role\": \"" + role + "\"";
        return """
                {"firstName": "Ny", "lastName": "Användare", "username": "%s",
                 "phone": "0700000000", "email": "%s@example.com", "password": "pw123456"%s}
                """.formatted(username, username, roleField);
    }

    private static String updateJson(String username, String passwordField, String roleField) {
        return """
                {"firstName": "Ändrad", "lastName": "Efternamn", "username": "%s",
                 "phone": "0709999999", "email": "%s@example.com"%s%s}
                """.formatted(username, username, passwordField, roleField);
    }

    // --- 1. Registrering kan inte ge admin ---

    @Test
    void anonymousRegistrationWithAdminRoleGetsUserRole() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newUserJson("hacker", "ROLE_ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ROLE_USER"))
                .andExpect(jsonPath("$.password").doesNotExist());

        assertThat(userRepo.findByUsername("hacker")).get()
                .extracting(User::getRole).isEqualTo("ROLE_USER");
    }

    @Test
    void anonymousRegistrationWithoutRoleGetsUserRole() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newUserJson("nyanvandare", null)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ROLE_USER"))
                .andExpect(jsonPath("$.noOfOrders").value(0));
    }

    @Test
    void registrationIgnoresClientSuppliedIdAndNoOfOrders() throws Exception {
        String json = """
                {"id": %d, "noOfOrders": 42, "firstName": "Ny", "lastName": "Användare",
                 "username": "fusk", "phone": "070", "email": "fusk@example.com", "password": "pw123456"}
                """.formatted(admin.getId());

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.noOfOrders").value(0));

        // Admin-kontot får inte ha skrivits över
        assertThat(userRepo.findById(admin.getId())).get()
                .extracting(User::getUsername).isEqualTo("admin");
    }

    @Test
    void regularUserCannotCreateAdmin() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newUserJson("kompis", "ROLE_ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ROLE_USER"));
    }

    @Test
    void adminCanCreateAdmin() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .with(httpBasic("admin", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newUserJson("admin2", "ROLE_ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ROLE_ADMIN"));
    }

    @Test
    void adminCreatingUserWithoutRoleGetsUserRole() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .with(httpBasic("admin", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newUserJson("vanlig", null)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("ROLE_USER"));
    }

    @Test
    void adminCannotCreateUserWithInvalidRole() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .with(httpBasic("admin", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newUserJson("superuser", "ROLE_SUPERUSER")))
                .andExpect(status().isBadRequest());

        assertThat(userRepo.findByUsername("superuser")).isEmpty();
    }

    // --- Admin-kontrollen hanterar anonyma anrop ---

    @Test
    void isAdminHandlesNullAuthentication() {
        assertThat(UserController.isAdmin(null)).isFalse();
    }

    @Test
    void isAdminHandlesAnonymousAuthenticationToken() {
        var anonymous = new AnonymousAuthenticationToken("key", "anonymousUser",
                AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS"));
        assertThat(UserController.isAdmin(anonymous)).isFalse();
    }

    @Test
    void isAdminHandlesUnauthenticatedTokenEvenWithAdminAuthority() {
        var unauthenticated = UsernamePasswordAuthenticationToken.unauthenticated("admin", "pw");
        assertThat(UserController.isAdmin(unauthenticated)).isFalse();
    }

    @Test
    void isAdminDistinguishesUserAndAdmin() {
        var user = UsernamePasswordAuthenticationToken.authenticated("kalle", null,
                AuthorityUtils.createAuthorityList("ROLE_USER"));
        var adminToken = UsernamePasswordAuthenticationToken.authenticated("admin", null,
                AuthorityUtils.createAuthorityList("ROLE_ADMIN"));
        assertThat(UserController.isAdmin(user)).isFalse();
        assertThat(UserController.isAdmin(adminToken)).isTrue();
    }

    // --- 2. Inga lösenord ut ---

    @Test
    void getAllUsersNeverContainsPassword() throws Exception {
        mockMvc.perform(get("/api/v1/users").with(httpBasic("admin", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].username").exists())
                .andExpect(content().string(not(containsString("password"))))
                .andExpect(content().string(not(containsString(admin.getPassword()))));
    }

    @Test
    void getUserByIdNeverContainsPassword() throws Exception {
        mockMvc.perform(get("/api/v1/users/{id}", regular.getId()).with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(regular.getId()))
                .andExpect(jsonPath("$.username").value("kalle"))
                .andExpect(jsonPath("$.firstName").value("Förnamn"))
                .andExpect(jsonPath("$.lastName").value("Efternamn"))
                .andExpect(jsonPath("$.phone").value("0701234567"))
                .andExpect(jsonPath("$.email").value("kalle@example.com"))
                .andExpect(jsonPath("$.noOfOrders").value(0))
                .andExpect(jsonPath("$.role").value("ROLE_USER"))
                .andExpect(content().string(not(containsString("password"))));
    }

    @Test
    void userCannotReadOtherUser() throws Exception {
        mockMvc.perform(get("/api/v1/users/{id}", admin.getId()).with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isForbidden());
    }

    // --- 2. Uppdatering ---

    @Test
    void updateWithoutPasswordKeepsPassword() throws Exception {
        mockMvc.perform(put("/api/v1/users/{id}", regular.getId())
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson("kalle", "", "")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ändrad"))
                .andExpect(content().string(not(containsString("password"))));

        // Det gamla lösenordet fungerar fortfarande
        mockMvc.perform(get("/api/v1/users/{id}", regular.getId()).with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isOk());
    }

    @Test
    void updateWithEmptyPasswordKeepsPassword() throws Exception {
        mockMvc.perform(put("/api/v1/users/{id}", regular.getId())
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson("kalle", ", \"password\": \"\"", "")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/users/{id}", regular.getId()).with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isOk());
    }

    @Test
    void updateWithNewPasswordChangesPassword() throws Exception {
        mockMvc.perform(put("/api/v1/users/{id}", regular.getId())
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson("kalle", ", \"password\": \"nyttLosen\"", "")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/users/{id}", regular.getId()).with(httpBasic("kalle", "nyttLosen")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/users/{id}", regular.getId()).with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userCannotChangeOwnRole() throws Exception {
        mockMvc.perform(put("/api/v1/users/{id}", regular.getId())
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson("kalle", "", ", \"role\": \"ROLE_ADMIN\"")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ROLE_USER"));

        assertThat(userRepo.findById(regular.getId())).get()
                .extracting(User::getRole).isEqualTo("ROLE_USER");
    }

    @Test
    void adminCanChangeRole() throws Exception {
        mockMvc.perform(put("/api/v1/users/{id}", regular.getId())
                        .with(httpBasic("admin", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson("kalle", "", ", \"role\": \"ROLE_ADMIN\"")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ROLE_ADMIN"));
    }

    @Test
    void adminCannotSetInvalidRole() throws Exception {
        mockMvc.perform(put("/api/v1/users/{id}", regular.getId())
                        .with(httpBasic("admin", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson("kalle", "", ", \"role\": \"ROLE_GOD\"")))
                .andExpect(status().isBadRequest());

        assertThat(userRepo.findById(regular.getId())).get()
                .extracting(User::getRole).isEqualTo("ROLE_USER");
    }

    @Test
    void updateIgnoresClientSuppliedNoOfOrders() throws Exception {
        String json = """
                {"firstName": "A", "lastName": "B", "username": "kalle", "phone": "070",
                 "email": "kalle@example.com", "noOfOrders": 99}
                """;
        mockMvc.perform(put("/api/v1/users/{id}", regular.getId())
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noOfOrders").value(0));
    }

    @Test
    void updateUnknownUserAsAdminGives404() throws Exception {
        mockMvc.perform(put("/api/v1/users/{id}", 999_999)
                        .with(httpBasic("admin", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson("finnsinte", "", "")))
                .andExpect(status().isNotFound());
    }

    @Test
    void userCannotUpdateOtherUser() throws Exception {
        mockMvc.perform(put("/api/v1/users/{id}", admin.getId())
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson("admin", "", "")))
                .andExpect(status().isForbidden());
    }

    // --- Fas 2: statuskoder, dubbletter och validering ---

    @Test
    void registrationGives201WithLocationHeader() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newUserJson("platsen", null)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern("/api/v1/users/\\d+")))
                .andExpect(result -> {
                    Long id = userRepo.findByUsername("platsen").orElseThrow().getId();
                    assertThat(result.getResponse().getHeader("Location")).isEqualTo("/api/v1/users/" + id);
                });
    }

    @Test
    void registrationWithTakenUsernameGives409() throws Exception {
        String json = """
                {"firstName": "Ny", "lastName": "Användare", "username": "kalle",
                 "phone": "070", "email": "annan@example.com", "password": "pw123456"}
                """;
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Användarnamnet är upptaget."));

        assertThat(userRepo.count()).isEqualTo(2);
    }

    @Test
    void registrationWithTakenEmailGives409() throws Exception {
        String json = """
                {"firstName": "Ny", "lastName": "Användare", "username": "nykalle",
                 "phone": "070", "email": "kalle@example.com", "password": "pw123456"}
                """;
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("E-postadressen används redan."));
    }

    @Test
    void updateToOtherUsersUsernameGives409() throws Exception {
        mockMvc.perform(put("/api/v1/users/{id}", regular.getId())
                        .with(httpBasic("admin", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson("admin", "", "")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Användarnamnet är upptaget."));
    }

    @Test
    void updateToOtherUsersEmailGives409() throws Exception {
        String json = """
                {"firstName": "A", "lastName": "B", "username": "kalle", "phone": "070",
                 "email": "admin@example.com"}
                """;
        mockMvc.perform(put("/api/v1/users/{id}", regular.getId())
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("E-postadressen används redan."));
    }

    @Test
    void registrationWithInvalidFieldsGives400WithFieldErrors() throws Exception {
        String json = """
                {"firstName": "", "lastName": "Användare", "username": "ogiltig",
                 "phone": "070", "email": "inte-en-epost", "password": "kort"}
                """;
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Valideringen misslyckades."))
                .andExpect(jsonPath("$.errors.length()").value(3))
                .andExpect(jsonPath("$.errors[?(@.field == 'firstName')].message").value("Förnamn måste anges."))
                .andExpect(jsonPath("$.errors[?(@.field == 'email')].message").value("Ogiltig e-postadress."))
                .andExpect(jsonPath("$.errors[?(@.field == 'password')].message")
                        .value("Lösenordet måste vara 8–72 tecken."));

        assertThat(userRepo.findByUsername("ogiltig")).isEmpty();
    }

    @Test
    void registrationWithoutPasswordGives400() throws Exception {
        String json = """
                {"firstName": "Ny", "lastName": "Användare", "username": "utanlosen",
                 "phone": "070", "email": "utanlosen@example.com"}
                """;
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("password"));
    }

    @Test
    void updateWithTooShortNewPasswordGives400() throws Exception {
        mockMvc.perform(put("/api/v1/users/{id}", regular.getId())
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson("kalle", ", \"password\": \"kort\"", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("password"));

        // Lösenordet är oförändrat
        mockMvc.perform(get("/api/v1/users/{id}", regular.getId()).with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isOk());
    }

    @Test
    void invalidRoleGivesProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .with(httpBasic("admin", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newUserJson("rollfel", "ROLE_GOD")))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Ogiltig roll: ROLE_GOD"));
    }

    @Test
    void getUnknownUserAsAdminGives404() throws Exception {
        mockMvc.perform(get("/api/v1/users/{id}", 999_999).with(httpBasic("admin", PASSWORD)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Användare med id 999999 hittades inte."));
    }

    @Test
    void deleteUnknownUserGives404() throws Exception {
        mockMvc.perform(delete("/api/v1/users/{id}", 999_999).with(httpBasic("admin", PASSWORD)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void deleteUserGives204() throws Exception {
        mockMvc.perform(delete("/api/v1/users/{id}", regular.getId()).with(httpBasic("admin", PASSWORD)))
                .andExpect(status().isNoContent());
        assertThat(userRepo.findById(regular.getId())).isEmpty();
    }

    @Test
    void regularUserCannotDeleteUser() throws Exception {
        mockMvc.perform(delete("/api/v1/users/{id}", admin.getId()).with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousCannotListUsers() throws Exception {
        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordGives401() throws Exception {
        mockMvc.perform(get("/api/v1/users/{id}", regular.getId()).with(httpBasic("kalle", "fel-losen")))
                .andExpect(status().isUnauthorized());
    }
}
