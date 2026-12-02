package com.wigell.config;

import com.wigell.dao.UserRepo;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * UserDetailsService bean som hämtar användardata från databasen via UserRepository.
     */
    @Bean
    public UserDetailsService userDetailsService(UserRepo userRepo) {
        return username -> userRepo.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Användare med namn " + username + " hittades inte."));
    }

    /**
     * Konfigurerar säkerhetsfilterkedjan.
     * Inkluderar:
     * - Öppen åtkomst till landingssidan ("/")
     * - CSRF-inaktivering (för API-baserade lösningar, var försiktig i produktion)
     * - CORS-konfiguration (endast i profilen dev)
     * - Specifika regler för API-endpoints
     * - HTTP Basic Authentication
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                // Använder bönan corsConfigurationSource om den finns (bara i profilen dev, se DevCorsConfig).
                // I produktion ligger frontend och backend på samma origin bakom nginx, så ingen CORS behövs.
                .cors(withDefaults())
                .authorizeHttpRequests(authorize -> authorize
                        // Öppna endpoints eller endpoints som har metodkontroll
                        .requestMatchers(HttpMethod.GET, "/api/v1/").permitAll() //Finns tillgänglig om någon vill bygga en landing page, ej skapad
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll() //Testad
                        .requestMatchers(HttpMethod.GET, "/api/v1/cars").permitAll() //Testad
                        .requestMatchers(HttpMethod.POST, "/api/v1/users").permitAll() //Testad
                        .requestMatchers(HttpMethod.GET, "/api/v1/bookings/**").authenticated() // ändrad

                        // Bilrelaterade endpoints
                        .requestMatchers(HttpMethod.GET, "/api/v1/cars/**").authenticated() //Testad
                        .requestMatchers(HttpMethod.POST, "/api/v1/cars").hasRole("ADMIN") //Testad
                        .requestMatchers(HttpMethod.PUT, "/api/v1/cars/**").hasRole("ADMIN") //Testad
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/cars/**").hasRole("ADMIN") //Testad

                        // Användarrelaterade endpoints
                        // GET-endpoints för att hämta användare är begränsade (ex. admin eller inloggad användare)
                        .requestMatchers(HttpMethod.GET, "/api/v1/users").hasRole("ADMIN") //Testad
                        .requestMatchers(HttpMethod.PUT, "/api/v1/users/**").authenticated() //Testad
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/users/**").hasRole("ADMIN") //Testad
                        .requestMatchers(HttpMethod.GET, "/api/v1/users/**").authenticated() //Testad

                        // Bokningsrelaterade endpoints
                        .requestMatchers(HttpMethod.POST, "/api/v1/bookings").hasRole("USER") //Testad
                        .requestMatchers(HttpMethod.PUT, "/api/v1/bookings/**").hasRole("ADMIN") //Testad
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/bookings/**").hasRole("ADMIN") //Testad


                        // Alla övriga endpoints kräver autentisering
                        .anyRequest().authenticated()
                )
                .httpBasic(basic -> basic.authenticationEntryPoint((request, response, authException) ->
                response.sendError(401, "Unauthorized")));

        return http.build();
    }
}
