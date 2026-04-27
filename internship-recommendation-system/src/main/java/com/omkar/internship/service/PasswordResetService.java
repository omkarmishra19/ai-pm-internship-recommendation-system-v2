package com.omkar.internship.service;

import com.omkar.internship.dto.ForgotPasswordResponse;
import com.omkar.internship.entity.PasswordResetToken;
import com.omkar.internship.entity.User;
import com.omkar.internship.repository.PasswordResetTokenRepository;
import com.omkar.internship.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;

@Service
public class PasswordResetService {

    private static final SecureRandom RANDOM = new SecureRandom();

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.password-reset.token-ttl-minutes:15}")
    private long tokenTtlMinutes;

    @Value("${app.password-reset.debug-return-token:false}")
    private boolean debugReturnToken;

    @Transactional
    public ForgotPasswordResponse requestReset(String email) {
        String normalizedEmail = normalizeEmail(email);

        if (normalizedEmail != null) {
            Optional<User> user = userRepository.findByEmail(normalizedEmail);
            if (user.isPresent()) {
                tokenRepository.deleteByUserId(user.get().getId());
                PasswordResetToken token = new PasswordResetToken();
                token.setUser(user.get());
                token.setToken(generateToken());
                token.setExpiresAt(Instant.now().plus(Duration.ofMinutes(Math.max(1, tokenTtlMinutes))));
                token.setUsedAt(null);
                tokenRepository.save(token);

                return new ForgotPasswordResponse(
                        "If the account exists, a reset link has been generated.",
                        debugReturnToken ? token.getToken() : null
                );
            }
        }

        return new ForgotPasswordResponse(
                "If the account exists, a reset link has been generated.",
                null
        );
    }

    @Transactional
    public void resetPassword(String tokenValue, String newPassword) {
        String token = normalizeToken(tokenValue);
        if (token == null) {
            throw new RuntimeException("Invalid reset token");
        }

        if (newPassword == null || newPassword.isBlank() || newPassword.trim().length() < 6) {
            throw new RuntimeException("Password must be at least 6 characters");
        }

        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid reset token"));

        if (resetToken.getUsedAt() != null) {
            throw new RuntimeException("Reset token is already used");
        }

        if (resetToken.getExpiresAt() != null && resetToken.getExpiresAt().isBefore(Instant.now())) {
            throw new RuntimeException("Reset token has expired");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword.trim()));
        userRepository.save(user);

        resetToken.setUsedAt(Instant.now());
        tokenRepository.save(resetToken);
        tokenRepository.deleteByUserId(user.getId());
    }

    private String generateToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }

        String trimmed = email.trim();
        if (trimmed.isEmpty()) {
            return null;
        }

        return trimmed.toLowerCase(Locale.ROOT);
    }

    private String normalizeToken(String token) {
        if (token == null) {
            return null;
        }

        String trimmed = token.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

