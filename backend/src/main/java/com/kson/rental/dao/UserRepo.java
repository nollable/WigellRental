package com.kson.rental.dao;

import com.kson.rental.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
public interface UserRepo extends JpaRepository<User, Long> {

        /**
         * Hämtar en användare baserat på användarnamn.
         *
         * @param username det användarnamn som ska hämtas
         * @return ett Optional med användaren, om den finns
         */
        Optional<User> findByUsername(String username);

        // Används för att upptäcka dubbletter innan en användare sparas.
        boolean existsByUsername(String username);

        boolean existsByEmail(String email);

        // Samma kontroll vid uppdatering, men användaren själv räknas inte som dubblett.
        boolean existsByUsernameAndIdNot(String username, Long id);

        boolean existsByEmailAndIdNot(String email, Long id);
}

