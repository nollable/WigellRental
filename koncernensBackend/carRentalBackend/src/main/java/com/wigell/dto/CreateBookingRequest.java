package com.wigell.dto;

import java.time.LocalDate;

/**
 * Begäran om att boka en bil. userId skickas inte; den tas alltid från den inloggade användaren.
 */
public record CreateBookingRequest(
        Long carId,
        LocalDate fromDate,
        LocalDate toDate
) {
}
