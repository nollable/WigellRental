package com.kson.rental.services;

import com.kson.rental.dao.UserRepo;
import com.kson.rental.dto.CreateUserRequest;
import com.kson.rental.dto.UpdateUserRequest;
import com.kson.rental.entities.User;
import com.kson.rental.exceptions.BadRequestException;
import com.kson.rental.exceptions.ConflictException;
import com.kson.rental.exceptions.NotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService {

    public static final String ROLE_USER = "ROLE_USER";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    private static final Set<String> ALLOWED_ROLES = Set.of(ROLE_USER, ROLE_ADMIN);
    private static final String USERNAME_TAKEN = "Användarnamnet är upptaget.";
    private static final String EMAIL_TAKEN = "E-postadressen används redan.";

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepo userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Hämtar alla användare.
     *
     * @return lista med alla användare.
     */
    public List<User> users() {
        return userRepo.findAll();
    }

    /**
     * Hämtar den aktuella användaren baserat på användarnamn.
     *
     * @param username användarnamnet som ska sökas.
     * @return Optional med användaren, tom om den inte finns.
     */
    public Optional<User> findCurrentUser(String username) {
        return userRepo.findByUsername(username);
    }

    /**
     * Uppdaterar en befintlig användare med nya uppgifter.
     * id och noOfOrders kan inte ändras via requesten.
     *
     * Tomt eller saknat lösenord betyder ingen ändring; annars antas det vara klartext och hashas.
     * Rollen ändras bara om anroparen är admin, och måste då vara ROLE_USER eller ROLE_ADMIN.
     *
     * @param id            användarens id.
     * @param request       de uppdaterade uppgifterna.
     * @param callerIsAdmin om anroparen är admin.
     * @return den uppdaterade användaren.
     * @throws NotFoundException   om användaren inte finns.
     * @throws ConflictException   om användarnamnet eller e-postadressen redan används av någon annan.
     * @throws BadRequestException om en admin anger en ogiltig roll.
     */
    public User updateUser(Long id, UpdateUserRequest request, boolean callerIsAdmin) {
        User user = getUser(id);

        if (userRepo.existsByUsernameAndIdNot(request.username(), id)) {
            throw new ConflictException(USERNAME_TAKEN);
        }
        if (userRepo.existsByEmailAndIdNot(request.email(), id)) {
            throw new ConflictException(EMAIL_TAKEN);
        }

        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setUsername(request.username());
        user.setPhone(request.phone());
        user.setEmail(request.email());

        if (request.password() != null && !request.password().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }

        // Bara admin får ändra roll. Saknas rollen behålls den befintliga.
        if (callerIsAdmin && request.role() != null && !request.role().isBlank()) {
            user.setRole(validateRole(request.role()));
        }

        return userRepo.save(user);
    }

    /**
     * Kontrollerar att rollen är en av de tillåtna och returnerar den.
     */
    private static String validateRole(String role) {
        String trimmed = role.trim();
        if (!ALLOWED_ROLES.contains(trimmed)) {
            throw new BadRequestException("Ogiltig roll: " + role);
        }
        return trimmed;
    }

    /**
     * Lägger till en ny användare.
     * Lösenordet krypteras innan användaren sparas.
     *
     * @param request       uppgifterna för den nya användaren.
     * @param callerIsAdmin om anroparen är en inloggad admin; bara då respekteras rollen i requesten.
     * @return det sparade användarobjektet.
     * @throws ConflictException   om användarnamnet eller e-postadressen redan används.
     * @throws BadRequestException om en admin anger en ogiltig roll.
     */
    public User addUser(CreateUserRequest request, boolean callerIsAdmin) {
        // Obligatoriska fält och format valideras redan i CreateUserRequest (@Valid i controllern).
        if (userRepo.existsByUsername(request.username())) {
            throw new ConflictException(USERNAME_TAKEN);
        }
        if (userRepo.existsByEmail(request.email())) {
            throw new ConflictException(EMAIL_TAKEN);
        }

        // Bara en inloggad admin får välja roll. Alla andra (även anonym registrering) blir ROLE_USER,
        // oavsett vad som skickas.
        String role = ROLE_USER;
        if (callerIsAdmin && request.role() != null && !request.role().isBlank()) {
            role = validateRole(request.role());
        }

        User user = new User(
                request.firstName(),
                request.lastName(),
                request.username(),
                request.phone(),
                request.email(),
                passwordEncoder.encode(request.password()),
                0,
                role
        );
        return userRepo.save(user);
    }


    /**
     * Tar bort en användare baserat på id.
     *
     * @param id användarens id.
     * @throws NotFoundException om användaren inte finns.
     */
    public void deleteUserById(Long id) {
        if (!userRepo.existsById(id)) {
            throw new NotFoundException(userNotFound(id));
        }
        userRepo.deleteById(id);
    }

    /**
     * Hämtar en specifik användare baserat på id.
     *
     * @param id användarens id.
     * @return användaren.
     * @throws NotFoundException om användaren inte finns.
     */
    public User getUser(Long id) {
        return userRepo.findById(id)
                .orElseThrow(() -> new NotFoundException(userNotFound(id)));
    }

    private static String userNotFound(Long id) {
        return "Användare med id " + id + " hittades inte.";
    }
}
