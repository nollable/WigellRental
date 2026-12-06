package com.kson.rental.controllers;

import com.kson.rental.dto.CreateUserRequest;
import com.kson.rental.dto.UpdateUserRequest;
import com.kson.rental.dto.UserResponse;
import com.kson.rental.entities.User;
import com.kson.rental.services.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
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
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.users().stream()
                .map(UserResponse::from)
                .toList();
        return ResponseEntity.ok(users);
    }

    /**
     * Hämtar en specifik användare baserat på id.
     * Användare kan endast hämta sina egna data, annars returneras 403 Forbidden.
     * Admin kan hämta valfri användare.
     *
     * Om användaren inte hittas returneras 404 Not Found.
     */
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
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUserById(id);
        return ResponseEntity.noContent().build();
    }
}
