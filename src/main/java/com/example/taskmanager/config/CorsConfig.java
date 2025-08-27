package com.example.taskmanager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Global CORS (Cross-Origin Resource Sharing) configuration for the application.
 * This configuration is crucial for allowing frontend applications hosted on different
 * domains to interact with this backend API securely.
 */
@Configuration
public class CorsConfig {

    /**
     * Creates a CorsConfigurationSource bean that defines the CORS policy.
     * This bean is automatically picked up by Spring Security when http.cors() is enabled.
     *
     * @return A configured CorsConfigurationSource instance.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Specify the list of allowed origins.
        // It's a best practice to list your frontend's specific domains instead of using "*".
        // For development, "http://localhost:3000" (React), "http://localhost:4200" (Angular),
        // or "http://localhost:8080" (Vue) are common.
        configuration.setAllowedOrigins(List.of("http://localhost:3000", "https://your-production-frontend-domain.com"));

        // Specify the list of allowed HTTP methods.
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        // Specify the list of allowed headers.
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "X-Requested-With"));

        // Allow credentials (e.g., cookies, authorization headers).
        // This is necessary for session-based or token-based authentication.
        configuration.setAllowCredentials(true);
        
        // Optionally, specify headers that the browser is allowed to access.
        // For example, if you send a new JWT in a header, you need to expose it.
        configuration.setExposedHeaders(List.of("Authorization"));

        // Set the maximum age (in seconds) for which the pre-flight response can be cached.
        // A value of 3600 means the browser can cache the OPTIONS response for one hour.
        configuration.setMaxAge(3600L);

        // Apply this CORS configuration to all paths in the application.
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}