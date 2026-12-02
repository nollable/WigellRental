package com.wigell.dto;

/**
 * Begäran om att skapa en användare. Klienten kan inte sätta id eller noOfOrders.
 * Rollen respekteras bara om anroparen är admin; annars blir den alltid ROLE_USER.
 */
public record CreateUserRequest(
        String firstName,
        String lastName,
        String username,
        String phone,
        String email,
        String password,
        String role
) {
}
