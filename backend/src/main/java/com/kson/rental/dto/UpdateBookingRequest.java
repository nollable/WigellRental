package com.kson.rental.dto;

import java.time.LocalDate;

/**
 * Admins begäran om att uppdatera en bokning.
 * Null (eller 0 för id:n) betyder "ingen ändring". active är primitiv för att behålla
 * tidigare beteende: saknas fältet blir bokningen inaktiv.
 */
public record UpdateBookingRequest(
        LocalDate fromDate,
        LocalDate toDate,
        Long userId,
        Long carId,
        boolean active
) {
}
