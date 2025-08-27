package com.example.taskmanager.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * A utility class for handling JSON Web Tokens (JWTs).
 * This class provides methods to generate, parse, and validate JWTs.
 * It is configured via application properties.
 */
@Component
public class JwtUtil {

    // Injects the JWT secret key from the application.yml file.
    // IMPORTANT: This key should be a long, random, Base64-encoded string.
    @Value("${application.security.jwt.secret-key}")
    private String secretKey;

    // Injects the access token expiration time in milliseconds from application.yml.
    @Value("${application.security.jwt.access-token-expiration}")
    private long accessTokenExpiration;
    
    // Injects the refresh token expiration time in milliseconds from application.yml.
    @Value("${application.security.jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    /**
     * Extracts the username (subject) from a given JWT.
     *
     * @param token The JWT from which to extract the username.
     * @return The username contained in the token.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * A generic method to extract a specific claim from a JWT.
     *
     * @param token          The JWT to parse.
     * @param claimsResolver A function to apply to the claims to extract the desired value.
     * @param <T>            The type of the claim to be returned.
     * @return The extracted claim.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Generates a new access token for a user.
     *
     * @param userDetails The user details object for whom the token is to be generated.
     * @return A newly generated JWT access token.
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }
    
    /**
     * Generates a new access token with extra claims for a user.
     *
     * @param extraClaims Additional claims to include in the JWT payload.
     * @param userDetails The user details object.
     * @return A newly generated JWT access token.
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        // Add user roles to the claims
        String roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));
        extraClaims.put("roles", roles);
        
        return buildToken(extraClaims, userDetails, accessTokenExpiration);
    }

    /**
     * Generates a new refresh token for a user.
     * Refresh tokens typically have a longer expiration and do not contain extra claims like roles.
     *
     * @param userDetails The user details object.
     * @return A newly generated JWT refresh token.
     */
    public String generateRefreshToken(UserDetails userDetails) {
        return buildToken(new HashMap<>(), userDetails, refreshTokenExpiration);
    }

    /**
     * Validates a JWT. The token is considered valid if the username matches and it has not expired.
     *
     * @param token       The JWT to validate.
     * @param userDetails The user details object to validate against.
     * @return true if the token is valid, false otherwise.
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    /**
     * Checks if a JWT has expired.
     *
     * @param token The JWT to check.
     * @return true if the token is expired, false otherwise.
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Extracts the expiration date from a JWT.
     *
     * @param token The JWT from which to extract the expiration date.
     * @return The expiration date.
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    
    /**
     * The core method to build a JWT.
     *
     * @param extraClaims Additional claims for the payload.
     * @param userDetails The user for whom the token is being created.
     * @param expiration  The expiration time in milliseconds.
     * @return The compacted JWT string.
     */
    private String buildToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails,
            long expiration
    ) {
        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }


    /**
     * Parses all claims from a given JWT.
     *
     * @param token The JWT to parse.
     * @return The claims contained within the token.
     */
    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Decodes the Base64 secret key and returns it as a Key object.
     * This is used for signing and verifying JWTs.
     *
     * @return The signing key.
     */
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}