package com.kson.rental.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Begäran om att skapa en användare. Klienten kan inte sätta id eller noOfOrders.
 * Rollen respekteras bara om anroparen är admin; annars blir den alltid ROLE_USER.
 * Lösenordet får vara högst 72 tecken eftersom BCrypt ignorerar resten.
 */
public record CreateUserRequest(
        @NotBlank(message = "Förnamn måste anges.")
        @Size(max = 100, message = "Förnamnet får vara högst 100 tecken.")
        String firstName,

        @NotBlank(message = "Efternamn måste anges.")
        @Size(max = 100, message = "Efternamnet får vara högst 100 tecken.")
        String lastName,

        @NotBlank(message = "Användarnamn måste anges.")
        @Size(min = 3, max = 50, message = "Användarnamnet måste vara 3–50 tecken.")
        String username,

        @NotBlank(message = "Telefonnummer måste anges.")
        @Size(max = 30, message = "Telefonnumret får vara högst 30 tecken.")
        String phone,

        @NotBlank(message = "E-postadress måste anges.")
        @Email(message = "Ogiltig e-postadress.")
        @Size(max = 255, message = "E-postadressen får vara högst 255 tecken.")
        String email,

        @NotBlank(message = "Lösenord måste anges.")
        @Size(min = 8, max = 72, message = "Lösenordet måste vara 8–72 tecken.")
        String password,

        String role
) {
}
