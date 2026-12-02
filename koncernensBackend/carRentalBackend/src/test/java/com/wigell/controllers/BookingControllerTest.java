package com.wigell.controllers;

import com.wigell.dao.BookingRepo;
import com.wigell.dao.CarRepo;
import com.wigell.dao.UserRepo;
import com.wigell.entities.Booking;
import com.wigell.entities.Car;
import com.wigell.entities.User;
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
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
                {"carId": %d, "userId": %d, "fromDate": "2026-12-10", "toDate": "2026-12-12"}
                """.formatted(car.getId(), other.getId());

        mockMvc.perform(post("/api/v1/bookings")
                        .with(httpBasic("kalle", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.userId").value(kalle.getId()))
                .andExpect(jsonPath("$.carId").value(car.getId()))
                .andExpect(jsonPath("$.fromDate").value("2026-12-10"))
                .andExpect(jsonPath("$.toDate").value("2026-12-12"))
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
                                {"carId": 999999, "fromDate": "2026-12-10", "toDate": "2026-12-12"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void createBookingRequiresLogin() throws Exception {
        mockMvc.perform(post("/api/v1/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"carId": %d, "fromDate": "2026-12-10", "toDate": "2026-12-12"}
                                """.formatted(car.getId())))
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
}
