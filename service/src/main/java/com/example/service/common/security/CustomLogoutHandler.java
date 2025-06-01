package com.example.service.common.security;

import com.example.service.entity.Token;
import com.example.service.repository.TokenRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;

/**
 * Custom logout handler that manages token invalidation during logout.
 * <p>
 * This handler processes logout requests by marking the associated JWT token as logged out
 * in the token repository, preventing further use of the token even if it hasn't expired.
 * </p>
 *
 * <p>Key features:
 * <ul>
 *   <li>Intercepts logout requests and processes the associated token</li>
 *   <li>Marks tokens as logged out in the database</li>
 *   <li>Handles cases where the Authorization header is missing or malformed</li>
 *   <li>Provides error logging for troubleshooting</li>
 * </ul>
 * </p>
 */
@Configuration
@RequiredArgsConstructor
public class CustomLogoutHandler implements LogoutHandler {

    private static final Logger logger = LoggerFactory.getLogger(CustomLogoutHandler.class);

    private final TokenRepository tokenRepository;

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return;
        }

        try {
            String token = authHeader.substring(7);
            Token storedToken = tokenRepository.findByAccessToken(token).orElse(null);

            if (storedToken != null) {
                storedToken.setLoggedOut(true);
                tokenRepository.save(storedToken);
            }
        } catch (Exception ex) {
            logger.error("Logout failed for token", ex);
        }
    }
}
