package com.kson.rental.dto;

import com.kson.rental.entities.Booking;

import java.time.LocalDate;

/**
 * Bokning som den exponeras i API:t.
 */
public record BookingResponse(
        Long id,
        LocalDate fromDate,
        LocalDate toDate,
        Long userId,
        Long carId,
        boolean active
) {
    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getFromDate(),
                booking.getToDate(),
                booking.getUserId(),
                booking.getCarId(),
                booking.isActive()
        );
    }
}
