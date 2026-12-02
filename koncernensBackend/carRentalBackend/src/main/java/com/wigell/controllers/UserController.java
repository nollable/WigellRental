package com.wigell.controllers;

import com.wigell.dto.BookingDTO;
import com.wigell.dto.CreateUserRequest;
import com.wigell.dto.UpdateUserRequest;
import com.wigell.dto.UserResponse;
import com.wigell.entities.Booking;
import com.wigell.entities.User;
import com.wigell.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Hämtar alla användare.
     */
    //Testad
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.users().stream()
                .map(UserResponse::from)
                .toList();
        return ResponseEntity.ok(users);
    }



/*    *//**
     * Endast admin kan hämta bokningar för en godtycklig userId.
     *//*
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @GetMapping("/{userId}/orders")
    public ResponseEntity<List<BookingDTO>> getOrdersForUser(
            @PathVariable Long userId) {

        List<BookingDTO> bookings = userService.getOrdersForUser(userId);
        if (bookings.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(bookings);
    }*/

    /**
     * Hämtar en specifik användare baserat på id.
     * Användare kan endast hämta sina egna data, annars returneras 403 Forbidden.
     * Admin kan hämta valfri användare.
     *
     * Om användaren inte hittas returneras 404 Not Found.
     */
    //Testad
    @PreAuthorize("#id == principal.id or hasRole('ROLE_ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
        Optional<User> userOptional = userService.getUser(id);
        return userOptional
                .map(UserResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    /**
     * Uppdaterar en befintlig användare.
     * id och noOfOrders kan inte ändras från klienten. Rollen ändras bara om anroparen är admin.
     *
     * @param id      Användarens id.
     * @param request De nya uppgifterna för användaren.
     * @return Uppdaterad användare, 404 Not Found om användaren inte finns,
     *         eller 400 Bad Request vid ogiltig roll.
     */
    //Testad
    @PreAuthorize("#id == principal.id or hasRole('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id,
                                        @RequestBody UpdateUserRequest request,
                                        Authentication authentication) {
        try {
            return userService.updateUser(id, request, isAdmin(authentication))
                    .<ResponseEntity<?>>map(user -> ResponseEntity.ok(UserResponse.from(user)))
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }


    /**
     * Skapar en ny användare.
     * Endpointen är öppen för registrering. Anonyma anropare och vanliga användare får alltid
     * ROLE_USER; bara en inloggad admin kan välja roll (ROLE_USER eller ROLE_ADMIN).
     */
    //Testad
    @PostMapping
    public ResponseEntity<?> addUser(@RequestBody CreateUserRequest request,
                                     Authentication authentication) {
        try {
            User newUser = userService.addUser(request, isAdmin(authentication));
            return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.from(newUser));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Avgör om anroparen är en inloggad admin.
     * Hanterar anonyma anrop: Spring skickar null för anonyma användare, men även en
     * AnonymousAuthenticationToken eller en oautentiserad token ger false.
     */
    static boolean isAdmin(Authentication authentication) {
        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken
                || !authentication.isAuthenticated()) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(a -> UserService.ROLE_ADMIN.equals(a.getAuthority()));
    }

    /**
     * Tar bort en användare baserat på id.
     */
    //Testad
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUserById(id);
        return ResponseEntity.noContent().build();
    }


    /// ////// Tillagd av mig Andreas

}
