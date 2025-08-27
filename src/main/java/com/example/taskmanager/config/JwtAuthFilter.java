package com.example.taskmanager.config;

import com.example.taskmanager.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * A custom Spring Security filter that runs once per request to process JWTs.
 * This filter is responsible for extracting the JWT from the Authorization header,
 * validating it, and setting the user's authentication details in the SecurityContext.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService; // Provided by Spring Security

    private static final String AUTH_HEADER_PREFIX = "Bearer ";

    /**
     * The main filtering logic. This method is called by the servlet container for each
     * incoming request.
     *
     * @param request     The incoming HTTP request.
     * @param response    The outgoing HTTP response.
     * @param filterChain The filter chain to pass the request and response to the next filter.
     * @throws ServletException If a servlet-specific error occurs.
     * @throws IOException      If an I/O error occurs.
     */
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        // 1. Extract the Authorization header.
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // 2. Check if the header is present and correctly formatted. If not, pass the request
        // down the filter chain and return.
        if (authHeader == null || !authHeader.startsWith(AUTH_HEADER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Extract the JWT from the header.
        jwt = authHeader.substring(AUTH_HEADER_PREFIX.length());

        try {
            // 4. Extract the user's email (subject) from the JWT.
            userEmail = jwtUtil.extractUsername(jwt);

            // 5. Check if the user email is valid and if the user is not already authenticated.
            // The SecurityContextHolder.getContext().getAuthentication() == null check ensures
            // that this logic is only executed once per request for an unauthenticated user.
            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // 6. Load user details from the database using the UserDetailsService.
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

                // 7. Validate the token against the retrieved user details.
                if (jwtUtil.isTokenValid(jwt, userDetails)) {
                    // 8. If the token is valid, create an authentication token.
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null, // Credentials are not needed for JWT-based auth
                            userDetails.getAuthorities()
                    );

                    // 9. Enhance the authentication token with details from the HTTP request.
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    // 10. Update the SecurityContextHolder with the new authentication token.
                    // This is the crucial step that marks the current user as authenticated.
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // If any exception occurs during token parsing or validation (e.g., ExpiredJwtException,
            // SignatureException), we do nothing. The request will proceed down the filter chain
            // without an authenticated user, and our security rules in SecurityConfig will deny access.
            // Proper exception handling would be done by the AuthenticationEntryPoint.
            logger.warn("JWT processing error: " + e.getMessage());
        }

        // 11. Pass the request and response to the next filter in the chain.
        filterChain.doFilter(request, response);
    }
}