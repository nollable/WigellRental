package com.wigell.controllers;

import com.wigell.dto.BookingDTO;
import com.wigell.dto.CreateUserRequest;
import com.wigell.dto.UpdateUserRequest;
import com.wigell.dto.UserResponse;
import com.wigell.entities.Booking;
import com.wigell.entities.User;
import com.wigell.services.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.List;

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
        return ResponseEntity.ok(UserResponse.from(userService.getUser(id)));
    }

    /**
     * Uppdaterar en befintlig användare.
     * id och noOfOrders kan inte ändras från klienten. Rollen ändras bara om anroparen är admin.
     *
     * @param id      Användarens id.
     * @param request De nya uppgifterna för användaren.
     * @return Uppdaterad användare, 404 om användaren inte finns, 400 vid valideringsfel
     *         eller ogiltig roll, 409 om användarnamnet eller e-postadressen redan används.
     */
    //Testad
    @PreAuthorize("#id == principal.id or hasRole('ROLE_ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id,
                                                   @Valid @RequestBody UpdateUserRequest request,
                                                   Authentication authentication) {
        User updated = userService.updateUser(id, request, isAdmin(authentication));
        return ResponseEntity.ok(UserResponse.from(updated));
    }


    /**
     * Skapar en ny användare.
     * Endpointen är öppen för registrering. Anonyma anropare och vanliga användare får alltid
     * ROLE_USER; bara en inloggad admin kan välja roll (ROLE_USER eller ROLE_ADMIN).
     *
     * @return 201 med Location-header, 400 vid valideringsfel eller ogiltig roll,
     *         409 om användarnamnet eller e-postadressen redan används.
     */
    //Testad
    @PostMapping
    public ResponseEntity<UserResponse> addUser(@Valid @RequestBody CreateUserRequest request,
                                                Authentication authentication) {
        User newUser = userService.addUser(request, isAdmin(authentication));
        // Relativ Location: en absolut URL byggd från requesten kan få fel värd/schema bakom nginx och Cloudflare.
        URI location = URI.create("/api/v1/users/" + newUser.getId());
        return ResponseEntity.created(location).body(UserResponse.from(newUser));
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
     * Tar bort en användare baserat på id. 404 om användaren inte finns.
     */
    //Testad
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUserById(id);
        return ResponseEntity.noContent().build();
    }


    /// ////// Tillagd av mig Andreas

}
