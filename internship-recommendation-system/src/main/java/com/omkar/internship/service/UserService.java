package com.omkar.internship.service;

import com.omkar.internship.entity.User;
import com.omkar.internship.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Register User
    public User registerUser(User user) {
        String normalizedName = normalize(user.getName());
        String normalizedUsername = normalize(user.getUsername());
        String normalizedEmail = normalize(user.getEmail()).toLowerCase(Locale.ROOT);
        String rawPassword = user.getPassword();

        if (normalizedName == null) {
            throw new RuntimeException("Full name is required");
        }

        if (normalizedUsername == null) {
            throw new RuntimeException("Username is required");
        }

        if (normalizedEmail == null) {
            throw new RuntimeException("Email is required");
        }

        if (rawPassword == null || rawPassword.isBlank()) {
            throw new RuntimeException("Password is required");
        }

        user.setName(normalizedName);
        user.setUsername(normalizedUsername);
        user.setEmail(normalizedEmail);

        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Email is already registered");
        }

        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new RuntimeException("Username is already taken");
        }

        user.setPassword(passwordEncoder.encode(rawPassword));
        return userRepository.save(user);
    }

    // Find by Email (used in login)
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public boolean passwordMatches(String rawPassword, String encodedPassword) {
        if (!isEncodedPassword(encodedPassword)) {
            return rawPassword.equals(encodedPassword);
        }

        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    public void upgradePasswordIfNeeded(User user, String rawPassword) {
        if (isEncodedPassword(user.getPassword())) {
            return;
        }

        if (rawPassword.equals(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(rawPassword));
            userRepository.save(user);
        }
    }

    private boolean isEncodedPassword(String password) {
        return password != null && password.startsWith("$2");
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
