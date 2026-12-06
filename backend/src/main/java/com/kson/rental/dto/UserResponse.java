package com.kson.rental.dto;

import com.kson.rental.entities.User;

/**
 * Användare som den exponeras i API:t. Innehåller aldrig lösenord eller hash.
 */
public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String username,
        String phone,
        String email,
        int noOfOrders,
        String role
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getUsername(),
                user.getPhone(),
                user.getEmail(),
                user.getNoOfOrders(),
                user.getRole()
        );
    }
}
