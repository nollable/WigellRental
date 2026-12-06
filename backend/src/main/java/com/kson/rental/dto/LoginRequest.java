package com.kson.rental.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Inloggningsuppgifter till /auth/login.
 */
public record LoginRequest(
        @NotBlank(message = "Användarnamn måste anges.")
        String username,

        @NotBlank(message = "Lösenord måste anges.")
        String password
) {
}
