package com.wigell.controllers;

import com.wigell.dto.BookingResponse;
import com.wigell.dto.CreateBookingRequest;
import com.wigell.dto.UpdateBookingRequest;
import com.wigell.entities.Booking;
import com.wigell.entities.User;
import com.wigell.services.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private static final Logger logger = LoggerFactory.getLogger(BookingController.class);
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     * Hämtar alla bokningar.
     *
     * @return ResponseEntity med lista över alla bokningar och HTTP-status OK.
     */
    //Testad
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping
    public ResponseEntity<List<BookingResponse>> getAllBookings() {
        List<Booking> bookings = bookingService.getAllBookings();
        return ResponseEntity.ok(toResponses(bookings));
    }

    /**
     * Hämtar alla bokningar för en specifik användare (userId).
     * Endast en admin får komma åt denna.
     */
    //Testad
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BookingResponse>> getBookingsForUser(@PathVariable Long userId) {
        List<Booking> bookings = bookingService.getMyOrders(userId);
        if (bookings.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(toResponses(bookings));
    }

    /**
     * Hämtar alla bokningar för den inloggade användaren.
     * Ingen path-variabel behövs, servern tar userId ur principal.
     * Returnerar 404 om ingen bokning hittas.
     */
    //Testad
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me")
    public ResponseEntity<List<BookingResponse>> getMyBookings(
            @AuthenticationPrincipal User currentUser) {

        Long userId = currentUser.getId();
        List<Booking> bookings = bookingService.getMyOrders(userId);

        if (bookings.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(toResponses(bookings));
    }
    /**
     * Hämtar alla aktiva bokningar.
     *
     * @return ResponseEntity med lista över aktiva bokningar och HTTP-status OK.
     */
    //Testad
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/active")
    public ResponseEntity<List<BookingResponse>> getActiveBookings() {
        List<Booking> activeBookings = bookingService.getActiveBookings();
        return ResponseEntity.ok(toResponses(activeBookings));
    }

    /**
     * Hämtar en enskild bokning med angivet ID.
     * Kontroll sker om username och password matchar userId i bokningen.
     */
    @PreAuthorize(
            "@bookingService.getBookingById(#id).orElse(null)?.userId == principal.id"
                    + " or hasRole('ROLE_ADMIN')"
    )
    @GetMapping("/{id}")
    //Testad
    public ResponseEntity<BookingResponse> getBookingById(@PathVariable Long id) {
        return bookingService.getBookingById(id)
                .map(BookingResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    /**
     * Skapar en ny bokning (order av bil).
     *
     * userId tas alltid från den inloggade användaren, aldrig från klienten.
     *
     * @param bookingRequest Bil och datum för bokningen.
     * @return ResponseEntity med HTTP-status 201 CREATED och den skapade bokningen,
     * Status 404 om bilens id inte hittas
     * annars INTERNAL_SERVER_ERROR vid fel.
     */
    //Testad
    @PostMapping
    public ResponseEntity<?> orderCar(
            @AuthenticationPrincipal User currentUser,
            @RequestBody CreateBookingRequest bookingRequest) {

        try {
            Booking created = bookingService.orderCar(currentUser.getId(), bookingRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(BookingResponse.from(created));
        } catch (IllegalArgumentException e) {
            String msg = e.getMessage();
            HttpStatus status = msg.contains("not found")
                    ? HttpStatus.NOT_FOUND
                    : HttpStatus.BAD_REQUEST;
            return ResponseEntity.status(status)
                    .body(Map.of("error", msg));
        } catch (Exception e) {
            logger.error("Fel vid skapande av bokning: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Ett internt fel uppstod"));
        }
    }


    /**
     * Uppdaterar en existerande bokning.
     *
     * @param id             Id för bokningen som ska uppdateras.
     * @param bookingDetails De nya uppgifterna för bokningen.
     * @return ResponseEntity med den uppdaterade bokningen och HTTP-status OK,
     *         eller 404 NOT_FOUND om bokningen inte kunde hittas.
     */
    //Testad
    @PutMapping("/{id}")
    public ResponseEntity<BookingResponse> updateOrder(@PathVariable long id, @RequestBody UpdateBookingRequest bookingDetails) {
        try {
            Booking updatedBooking = bookingService.updateOrder(id, bookingDetails);
            if (updatedBooking != null) {
                return new ResponseEntity<>(BookingResponse.from(updatedBooking), HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            logger.error("Fel vid uppdatering av bokning med id {}: {}", id, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    /**
     * Kunden returnerar en bokning.
     *
     * @param id Id för bokningen som ska returneras.
     * @return ResponseEntity med den returnerade bokningen och HTTP-status OK,
     *         eller 404 NOT_FOUND om bokningen inte kunde hittas.
     */
    //Testad
    @PutMapping("/return/{id}")
    public ResponseEntity<BookingResponse> returnCar(@PathVariable long id) {
        try {
            Booking returnedBooking = bookingService.returnCar(id);
            if (returnedBooking != null) {
                return new ResponseEntity<>(BookingResponse.from(returnedBooking), HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            logger.error("Fel vid uppdatering av bokning med id {}: {}", id, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    /**
     * Tar bort en bokning baserat på id.
     *
     * @param id Id för bokningen som ska tas bort.
     * @return ResponseEntity med HTTP-status NO_CONTENT vid lyckad borttagning,
     *         annars INTERNAL_SERVER_ERROR vid fel.
     */
    //Testad
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBooking(@PathVariable Long id) {
        try {
            bookingService.deleteBookingById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("Fel vid borttagning av bokning med id {}: {}", id, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private static List<BookingResponse> toResponses(List<Booking> bookings) {
        return bookings.stream().map(BookingResponse::from).toList();
    }
}
