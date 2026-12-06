package com.kson.rental.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Begäran om att boka en bil. userId skickas inte; den tas alltid från den inloggade användaren.
 */
public record CreateBookingRequest(
        @NotNull(message = "Bil måste anges.")
        Long carId,

        @NotNull(message = "Startdatum måste anges.")
        @FutureOrPresent(message = "Startdatum får inte ligga i det förflutna.")
        LocalDate fromDate,

        @NotNull(message = "Slutdatum måste anges.")
        LocalDate toDate
) {
    /**
     * Klassnivåkontroll: startdatum får inte ligga efter slutdatum.
     * Saknas något av datumen hanteras det av @NotNull ovan. Fältfelet heter "dateRangeValid".
     */
    @JsonIgnore
    @AssertTrue(message = "Startdatum får inte ligga efter slutdatum.")
    public boolean isDateRangeValid() {
        return fromDate == null || toDate == null || !fromDate.isAfter(toDate);
    }
}
