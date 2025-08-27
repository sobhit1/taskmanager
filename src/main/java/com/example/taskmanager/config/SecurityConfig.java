package com.example.taskmanager.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * SecurityConfig configures our application's security settings.
 * It sets up JWT-based authentication and authorization, defines public endpoints,
 * and secures all other endpoints.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true) // Enables method-level security annotations like @PreAuthorize
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;

    // A list of public URLs that do not require authentication.
    private static final String[] PUBLIC_URLS = {
            "/api/v1/auth/**",
            // Swagger/OpenAPI documentation endpoints
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html"
    };

    /**
     * Defines the main security filter chain for the application.
     * This bean configures how HTTP requests are handled by Spring Security.
     *
     * @param http The HttpSecurity object to be configured.
     * @return A SecurityFilterChain that specifies the security configuration.
     * @throws Exception if an error occurs during configuration.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF protection, as it's not needed for stateless REST APIs using JWTs.
                .csrf(AbstractHttpConfigurer::disable)
                
                // Configure authorization rules for different endpoints.
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(PUBLIC_URLS).permitAll() // Allow public access to specified URLs.
                        .anyRequest().authenticated() // All other requests must be authenticated.
                )
                
                // Configure session management to be stateless.
                // This ensures that no session is created or used by Spring Security, which is ideal for REST APIs.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                
                // Set the custom authentication provider.
                .authenticationProvider(authenticationProvider())
                
                // Add the custom JWT authentication filter before the standard UsernamePasswordAuthenticationFilter.
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Creates an AuthenticationProvider bean that uses our custom UserDetailsService
     * and PasswordEncoder.
     *
     * @return An AuthenticationProvider instance.
     */
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        // Set the custom user details service to load user-specific data.
        authProvider.setUserDetailsService(userDetailsService);
        // Set the password encoder to be used for verifying passwords.
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Exposes the AuthenticationManager as a bean.
     * This is required by Spring Security for handling authentication processes.
     *
     * @param config The AuthenticationConfiguration from which to get the AuthenticationManager.
     * @return The configured AuthenticationManager.
     * @throws Exception if an error occurs while retrieving the AuthenticationManager.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Defines the PasswordEncoder bean to be used for hashing and verifying passwords.
     * We use BCrypt, a strong, widely-used hashing algorithm.
     *
     * @return A PasswordEncoder instance.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}