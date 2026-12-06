package com.kson.rental.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * CORS för lokal utveckling. Aktiveras bara med profilen dev och tillåter bara Vites dev-server.
 * I produktion finns ingen CORS-konfiguration: frontend och backend delar origin bakom nginx.
 * (Vite-proxyn gör att även dev normalt är same-origin; detta behövs bara vid direktanrop mot :8080.)
 */
@Configuration
@Profile("dev")
public class DevCorsConfig {

    static final String DEV_ORIGIN = "http://localhost:5173";

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowCredentials(true);
        configuration.setAllowedOrigins(List.of(DEV_ORIGIN));
        configuration.setAllowedHeaders(List.of("Origin", "Content-Type", "Accept", "Authorization"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
