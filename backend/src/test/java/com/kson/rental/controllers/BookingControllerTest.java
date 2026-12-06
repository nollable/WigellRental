package com.kson.rental.controllers;

import com.kson.rental.dao.BookingRepo;
import com.kson.rental.dao.CarRepo;
import com.kson.rental.dao.UserRepo;
import com.kson.rental.entities.Booking;
import com.kson.rental.entities.Car;
import com.kson.rental.entities.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integrationstester för /api/v1/bookings mot hela appen (riktig säkerhetskonfig) och H2.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BookingControllerTest {

    private static final String PASSWORD = "secret123";

    // Relativa datum, eftersom fromDate måste vara idag eller senare (@FutureOrPresent)
    private static final LocalDate FROM = LocalDate.now().plusDays(10);
    private static final LocalDate TO = FROM.plusDays(2);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private BookingRepo bookingRepo;

    @Autowired
    private CarRepo carRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User kalle;
    private User other;
    private Car car;

    @BeforeEach
    void setUp() {
        bookingRepo.deleteAll();
        carRepo.deleteAll();
        userRepo.deleteAll();
        saveUser("admin", "ROLE_ADMIN");
        kalle = saveUser("kalle", "ROLE_USER");
        other = saveUser("other", "ROLE_USER");
        car = carRepo.save(new Car("Volvo", "V70", "AC", "GPS", "Drag", "Kombi", 500.0, false));
    }

    private User saveUser(String username, String role) {
        return userRepo.save(new User("Förnamn", "Efternamn", username, "070",
                username + "@example.com", passwordEncoder.encode(PASSWORD), 0, role));
    }

    @Test
    void createBookingTakesUserIdFromPrincipal() throws Exception {
        // Klienten försöker boka i någon annans namn; userId ska ignoreras
        String json = """
                {"carId": %d, "userId": %d, "fromDate": "%s", "toDate": "%s"}
                """.formatted(car.getId(), other.getId(), FROM, TO);

        mockMvc.perform(post("/api/v1/bookings")
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.userId").value(kalle.getId()))
                .andExpect(jsonPath("$.carId").value(car.getId()))
                .andExpect(jsonPath("$.fromDate").value(FROM.toString()))
                .andExpect(jsonPath("$.toDate").value(TO.toString()))
                .andExpect(jsonPath("$.active").value(true));

        List<Booking> bookings = bookingRepo.findAll();
        assertThat(bookings).hasSize(1);
        assertThat(bookings.get(0).getUserId()).isEqualTo(kalle.getId());
        assertThat(bookingRepo.findAllByUserId(other.getId())).isEmpty();
    }

    @Test
    void createBookingForUnknownCarGives404() throws Exception {
        mockMvc.perform(post("/api/v1/bookings")
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"carId": 999999, "fromDate": "%s", "toDate": "%s"}
                                """.formatted(FROM, TO)))
                .andExpect(status().isNotFound());
    }

    @Test
    void createBookingRequiresLogin() throws Exception {
        mockMvc.perform(post("/api/v1/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"carId": %d, "fromDate": "%s", "toDate": "%s"}
                                """.formatted(car.getId(), FROM, TO)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getMyBookingsReturnsBookingResponses() throws Exception {
        bookingRepo.save(new Booking(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3),
                kalle.getId(), car.getId(), true));
        bookingRepo.save(new Booking(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3),
                other.getId(), car.getId(), true));

        mockMvc.perform(get("/api/v1/bookings/me").with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value(kalle.getId()))
                .andExpect(jsonPath("$[0].carId").value(car.getId()))
                .andExpect(jsonPath("$[0].fromDate").value("2026-12-01"))
                .andExpect(jsonPath("$[0].active").value(true));
    }

    @Test
    void adminGetsAllBookings() throws Exception {
        bookingRepo.save(new Booking(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3),
                kalle.getId(), car.getId(), true));

        mockMvc.perform(get("/api/v1/bookings").with(httpBasic("admin", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value(kalle.getId()));
    }

    @Test
    void userCannotReadOtherUsersBooking() throws Exception {
        Booking booking = bookingRepo.save(new Booking(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3),
                other.getId(), car.getId(), true));

        mockMvc.perform(get("/api/v1/bookings/{id}", booking.getId()).with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanUpdateBooking() throws Exception {
        Booking booking = bookingRepo.save(new Booking(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3),
                kalle.getId(), car.getId(), true));

        // Samma form som EditBookingModal skickar (inklusive extra fält som ignoreras)
        String json = """
                {"id": %d, "username": "kalle", "fromDate": "2026-12-05", "toDate": "2026-12-07",
                 "userId": %d, "carId": %d, "active": false}
                """.formatted(booking.getId(), other.getId(), car.getId());

        mockMvc.perform(put("/api/v1/bookings/{id}", booking.getId())
                        .with(httpBasic("admin", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(booking.getId()))
                .andExpect(jsonPath("$.fromDate").value("2026-12-05"))
                .andExpect(jsonPath("$.toDate").value("2026-12-07"))
                .andExpect(jsonPath("$.userId").value(other.getId()))
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void userCannotUpdateBooking() throws Exception {
        Booking booking = bookingRepo.save(new Booking(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 3),
                kalle.getId(), car.getId(), true));

        mockMvc.perform(put("/api/v1/bookings/{id}", booking.getId())
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": false}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateUnknownBookingGives404() throws Exception {
        mockMvc.perform(put("/api/v1/bookings/{id}", 999_999)
                        .with(httpBasic("admin", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": true}"))
                .andExpect(status().isNotFound());
    }

    // --- Fas 2: statuskoder och ProblemDetail ---

    private Booking saveBookingFor(User user) {
        return bookingRepo.save(new Booking(FROM, TO, user.getId(), car.getId(), true));
    }

    private String bookingJson(Object carId, Object fromDate, Object toDate) {
        return """
                {"carId": %s, "fromDate": %s, "toDate": %s}
                """.formatted(carId, quote(fromDate), quote(toDate));
    }

    private static String quote(Object value) {
        return value == null ? "null" : "\"" + value + "\"";
    }

    @Test
    void getMyBookingsWithoutBookingsGivesEmptyList() throws Exception {
        mockMvc.perform(get("/api/v1/bookings/me").with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void adminGetsEmptyListForUserWithoutBookings() throws Exception {
        mockMvc.perform(get("/api/v1/bookings/user/{id}", kalle.getId()).with(httpBasic("admin", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void adminGetsBookingsForUnknownUserGives404() throws Exception {
        mockMvc.perform(get("/api/v1/bookings/user/{id}", 999_999).with(httpBasic("admin", PASSWORD)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Användare med id 999999 hittades inte."));
    }

    @Test
    void unknownBookingGives404ForRegularUser() throws Exception {
        mockMvc.perform(get("/api/v1/bookings/{id}", 999_999).with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Bokning med id 999999 hittades inte."));
    }

    @Test
    void forbiddenBookingDoesNotLeakContent() throws Exception {
        Booking booking = saveBookingFor(other);

        mockMvc.perform(get("/api/v1/bookings/{id}", booking.getId()).with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isForbidden())
                .andExpect(content().string(not(containsString("fromDate"))))
                .andExpect(content().string(not(containsString("userId"))));
    }

    @Test
    void ownerCanReadOwnBooking() throws Exception {
        Booking booking = saveBookingFor(kalle);

        mockMvc.perform(get("/api/v1/bookings/{id}", booking.getId()).with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(booking.getId()))
                .andExpect(jsonPath("$.userId").value(kalle.getId()));
    }

    @Test
    void adminCanReadAnyBooking() throws Exception {
        Booking booking = saveBookingFor(kalle);

        mockMvc.perform(get("/api/v1/bookings/{id}", booking.getId()).with(httpBasic("admin", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(booking.getId()));
    }

    @Test
    void anonymousCannotReadBooking() throws Exception {
        Booking booking = saveBookingFor(kalle);

        mockMvc.perform(get("/api/v1/bookings/{id}", booking.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void returnUnknownBookingGives404() throws Exception {
        mockMvc.perform(put("/api/v1/bookings/return/{id}", 999_999).with(httpBasic("admin", PASSWORD)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void returnBookingMakesItInactive() throws Exception {
        Booking booking = saveBookingFor(kalle);

        mockMvc.perform(put("/api/v1/bookings/return/{id}", booking.getId()).with(httpBasic("admin", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void deleteUnknownBookingGives404() throws Exception {
        mockMvc.perform(delete("/api/v1/bookings/{id}", 999_999).with(httpBasic("admin", PASSWORD)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void deleteBookingGives204() throws Exception {
        Booking booking = saveBookingFor(kalle);

        mockMvc.perform(delete("/api/v1/bookings/{id}", booking.getId()).with(httpBasic("admin", PASSWORD)))
                .andExpect(status().isNoContent());
        assertThat(bookingRepo.findById(booking.getId())).isEmpty();
    }

    @Test
    void createBookingWithMissingFieldsGives400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/v1/bookings")
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(null, null, null)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Valideringen misslyckades."))
                .andExpect(jsonPath("$.errors[?(@.field == 'carId')]").exists())
                .andExpect(jsonPath("$.errors[?(@.field == 'fromDate')]").exists())
                .andExpect(jsonPath("$.errors[?(@.field == 'toDate')]").exists());

        assertThat(bookingRepo.findAll()).isEmpty();
    }

    @Test
    void createBookingInThePastGives400() throws Exception {
        LocalDate yesterday = LocalDate.now().minusDays(1);

        mockMvc.perform(post("/api/v1/bookings")
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(car.getId(), yesterday, TO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("fromDate"))
                .andExpect(jsonPath("$.errors[0].message").value("Startdatum får inte ligga i det förflutna."));
    }

    @Test
    void createBookingStartingTodayIsAllowed() throws Exception {
        LocalDate today = LocalDate.now();

        mockMvc.perform(post("/api/v1/bookings")
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(car.getId(), today, today)))
                .andExpect(status().isCreated());
    }

    @Test
    void createBookingWithFromAfterToGives400() throws Exception {
        mockMvc.perform(post("/api/v1/bookings")
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(car.getId(), TO, FROM)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("dateRangeValid"))
                .andExpect(jsonPath("$.errors[0].message").value("Startdatum får inte ligga efter slutdatum."));
    }

    @Test
    void createBookingWithMalformedJsonGives400() throws Exception {
        mockMvc.perform(post("/api/v1/bookings")
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"carId\": "))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Begärans innehåll kunde inte läsas."));
    }

    @Test
    void createBookingWithInvalidDateGives400() throws Exception {
        mockMvc.perform(post("/api/v1/bookings")
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(car.getId(), "2026-13-45", TO)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void adminCannotCreateBooking() throws Exception {
        mockMvc.perform(post("/api/v1/bookings")
                        .with(httpBasic("admin", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(car.getId(), FROM, TO)))
                .andExpect(status().isForbidden());
    }
}
