package com.wigell.dto;

/**
 * Begäran om att uppdatera en användare. Klienten kan inte sätta id eller noOfOrders.
 * Tomt eller saknat lösenord betyder att lösenordet inte ändras.
 * Rollen används bara om anroparen är admin.
 */
public record UpdateUserRequest(
        String firstName,
        String lastName,
        String username,
        String phone,
        String email,
        String password,
        String role
) {
}
