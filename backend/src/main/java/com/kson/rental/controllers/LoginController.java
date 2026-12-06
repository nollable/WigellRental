package com.kson.rental.controllers;

import com.kson.rental.dto.LoginRequest;
import com.kson.rental.entities.User;
import com.kson.rental.services.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class LoginController {

    private final PasswordEncoder passwordEncoder;
    private final UserService userService;

    @Autowired
    public LoginController(PasswordEncoder passwordEncoder, UserService userService) {
        this.passwordEncoder = passwordEncoder;
        this.userService = userService;
    }

    /**
     * Kontrollerar inloggningsuppgifter (användarnamn och lösenord).
     * Vid lyckad kontroll returneras id, användarnamn och en flagga (isAdmin) som anger om
     * användaren har administratörsbehörighet.
     * Fel användarnamn eller lösenord ger 401 (samma svar i båda fallen), saknade fält ger 400.
     *
     * @param loginRequest användarnamn och lösenord.
     * @return ResponseEntity med ett JSON-objekt
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        return userService.findCurrentUser(loginRequest.username())
                .filter(user -> passwordEncoder.matches(loginRequest.password(), user.getPassword()))
                .<ResponseEntity<?>>map(user -> ResponseEntity.ok(loginResponse(user)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,
                                "Fel användarnamn eller lösenord.")));
    }

    private static Map<String, Object> loginResponse(User user) {
        boolean isAdmin = UserService.ROLE_ADMIN.equals(user.getRole());
        return Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "isAdmin", isAdmin);
    }
}
