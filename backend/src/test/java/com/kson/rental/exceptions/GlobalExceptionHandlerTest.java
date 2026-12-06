package com.kson.rental.exceptions;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testar handlerns skyddsnät med en controller som bara finns i testet.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(GlobalExceptionHandlerTest.ThrowingController.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @RestController
    static class ThrowingController {

        @GetMapping("/api/v1/test/unexpected")
        String unexpected() {
            throw new IllegalStateException("hemlig intern detalj");
        }

        @GetMapping("/api/v1/test/integrity")
        String integrity() {
            throw new DataIntegrityViolationException("Duplicate entry 'kalle' for key 'UK_username'");
        }

        @GetMapping("/api/v1/test/date")
        String date() {
            return LocalDate.parse("inte-ett-datum").toString();
        }
    }

    @Test
    @WithMockUser
    void unexpectedExceptionGives500WithoutInternalDetails() throws Exception {
        mockMvc.perform(get("/api/v1/test/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.detail").value("Ett internt fel uppstod."))
                .andExpect(content().string(not(containsString("hemlig"))))
                .andExpect(content().string(not(containsString("IllegalStateException"))));
    }

    @Test
    @WithMockUser
    void dataIntegrityViolationGives409WithoutSqlDetails() throws Exception {
        mockMvc.perform(get("/api/v1/test/integrity"))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().string(not(containsString("UK_username"))));
    }

    @Test
    @WithMockUser
    void dateTimeParseExceptionGives400() throws Exception {
        mockMvc.perform(get("/api/v1/test/date"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    @WithMockUser
    void unknownRouteGives404NotServerError() throws Exception {
        mockMvc.perform(get("/api/v1/finns-inte"))
                .andExpect(status().isNotFound());
    }

    @Test
    void anonymousStillGets401() throws Exception {
        mockMvc.perform(get("/api/v1/test/unexpected"))
                .andExpect(status().isUnauthorized());
    }
}
