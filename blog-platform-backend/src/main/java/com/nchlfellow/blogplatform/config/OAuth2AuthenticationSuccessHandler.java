package com.nchlfellow.blogplatform.config;
import com.nchlfellow.blogplatform.model.Users;
import com.nchlfellow.blogplatform.repository.UsersRepository;
import com.nchlfellow.blogplatform.service.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;

@Component
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    private final UsersRepository usersRepository;
    private final JwtService jwtService;
    private final String frontendUrl;

    public OAuth2AuthenticationSuccessHandler(UsersRepository usersRepository, JwtService jwtService, @Value("${app.frontend-url}") String frontendUrl) {
        this.usersRepository = usersRepository;
        this.jwtService = jwtService;
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        Map<String, Object> attributes = oauthUser.getAttributes();

// Google returns 'email' and 'sub' (subject) and 'name' and 'picture'
        String email = (String) attributes.get("email");
        String name = (String) attributes.getOrDefault("name", "");

// Find or create user
        Users user = usersRepository.findByEmail(email).orElseGet(() -> {
            Users u = new Users();
            u.setEmail(email);
            u.setName(name);
            u.setPassword(null); // OAuth user — no local password
            u.setRole("ROLE_AUTHOR");
            u.setAddress("OAuth_USER");
            u.setCreatedAt(LocalDateTime.ofInstant(Instant.ofEpochMilli(System.currentTimeMillis()), ZoneId.systemDefault()));
            return usersRepository.save(u);
        });

// Generate tokens via your existing JwtService
        String accessToken = jwtService.generateToken(user.getEmail(), 20 * 60 * 1000); // 20 minutes
        String refreshToken = jwtService.generateRefreshToken(user.getEmail(), 7L * 24 * 60 * 60 * 1000); // 7 days


// Option A: redirect to frontend with tokens in query params (simple)
        String redirectUrl = String.format("%s/oauth-success?accessToken=%s&refreshToken=%s", frontendUrl, accessToken, refreshToken);
        response.sendRedirect(redirectUrl);

// Option B (recommended for production): set httpOnly cookies and redirect to frontend path without tokens in URL.
    }
}