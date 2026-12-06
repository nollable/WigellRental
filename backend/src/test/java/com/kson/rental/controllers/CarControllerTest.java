package com.kson.rental.controllers;

import com.kson.rental.dao.BookingRepo;
import com.kson.rental.dao.CarRepo;
import com.kson.rental.dao.UserRepo;
import com.kson.rental.entities.Car;
import com.kson.rental.entities.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integrationstester för felhanteringen i /api/v1/cars mot hela appen och H2.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CarControllerTest {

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

    private Car car;

    @BeforeEach
    void setUp() {
        bookingRepo.deleteAll();
        carRepo.deleteAll();
        userRepo.deleteAll();
        saveUser("admin", "ROLE_ADMIN");
        saveUser("kalle", "ROLE_USER");
        car = carRepo.save(new Car("Volvo", "V70", "AC", "GPS", "Drag", "Kombi", 500.0, false));
    }

    private void saveUser(String username, String role) {
        userRepo.save(new User("Förnamn", "Efternamn", username, "070",
                username + "@example.com", passwordEncoder.encode(PASSWORD), 0, role));
    }

    /** Samma formdata som EditCarModal skickar. */
    private static MockMultipartHttpServletRequestBuilder updateCarRequest(Object id) {
        return updateCarRequest(id, "600");
    }

    private static MockMultipartHttpServletRequestBuilder updateCarRequest(Object id, String price) {
        MockMultipartHttpServletRequestBuilder request = multipart(HttpMethod.PUT, "/api/v1/cars/{id}", id);
        request.param("name", "Saab")
                .param("model", "9-5")
                .param("feature1", "AC")
                .param("feature2", "GPS")
                .param("feature3", "Drag")
                .param("type", "Sedan")
                .param("price", price)
                .param("booked", "false");
        return request;
    }

    @Test
    void getUnknownCarGives404() throws Exception {
        mockMvc.perform(get("/api/v1/cars/{id}", 999_999).with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Bil med id 999999 hittades inte."));
    }

    @Test
    void getCarGives200() throws Exception {
        mockMvc.perform(get("/api/v1/cars/{id}", car.getId()).with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Volvo"));
    }

    @Test
    void deleteUnknownCarGives404() throws Exception {
        mockMvc.perform(delete("/api/v1/cars/{id}", 999_999).with(httpBasic("admin", PASSWORD)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void regularUserCannotDeleteCar() throws Exception {
        mockMvc.perform(delete("/api/v1/cars/{id}", car.getId()).with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isForbidden());
        assertThat(carRepo.findById(car.getId())).isPresent();
    }

    @Test
    void updateCarGives200() throws Exception {
        mockMvc.perform(updateCarRequest(car.getId()).with(httpBasic("admin", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Saab"));
    }

    @Test
    void updateUnknownCarGives404() throws Exception {
        mockMvc.perform(updateCarRequest(999_999).with(httpBasic("admin", PASSWORD)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void updateCarWithInvalidPriceGives400() throws Exception {
        mockMvc.perform(updateCarRequest(car.getId(), "dyr").with(httpBasic("admin", PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Ogiltigt värde för 'price': 'dyr'."));
    }

    @Test
    void addCarWithMissingFieldGives400() throws Exception {
        mockMvc.perform(multipart("/api/v1/cars")
                        .param("name", "Saab")
                        .with(httpBasic("admin", PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Parametern 'model' saknas."));
    }

    @Test
    void availableCarsGives200() throws Exception {
        mockMvc.perform(get("/api/v1/cars/available")
                        .param("from", "2027-01-01")
                        .param("to", "2027-01-05")
                        .with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void availableCarsWithFromAfterToGives400() throws Exception {
        mockMvc.perform(get("/api/v1/cars/available")
                        .param("from", "2027-01-05")
                        .param("to", "2027-01-01")
                        .with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Startdatum får inte ligga efter slutdatum."));
    }

    @Test
    void availableCarsWithInvalidDateGives400() throws Exception {
        mockMvc.perform(get("/api/v1/cars/available")
                        .param("from", "imorgon")
                        .param("to", "2027-01-01")
                        .with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void availableCarsWithoutParametersGives400() throws Exception {
        mockMvc.perform(get("/api/v1/cars/available").with(httpBasic("kalle", PASSWORD)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Parametern 'from' saknas."));
    }

    @Test
    void availableCarsRequiresLogin() throws Exception {
        mockMvc.perform(get("/api/v1/cars/available")
                        .param("from", "2027-01-01")
                        .param("to", "2027-01-05"))
                .andExpect(status().isUnauthorized());
    }
}
