package com.omkar.internship.service;

import com.omkar.internship.entity.Role;
import com.omkar.internship.entity.User;
import com.omkar.internship.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void registerUserEncodesPasswordBeforeSaving() {
        User user = new User(null, "Omkar Mishra", "omkar123", "omkar@example.com", "plainPassword", Role.STUDENT);
        when(userRepository.findByEmail("omkar@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByUsername("omkar123")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("plainPassword")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User savedUser = userService.registerUser(user);

        assertEquals("encodedPassword", savedUser.getPassword());
        assertEquals("omkar123", savedUser.getUsername());
        verify(passwordEncoder).encode("plainPassword");
        verify(userRepository).save(user);
    }

    @Test
    void registerUserRejectsDuplicateEmail() {
        User existingUser = new User(1L, "Existing User", "existing123", "omkar@example.com", "encodedPassword", Role.STUDENT);
        User newUser = new User(null, "Omkar Mishra", "omkar123", "omkar@example.com", "plainPassword", Role.STUDENT);
        when(userRepository.findByEmail("omkar@example.com")).thenReturn(Optional.of(existingUser));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.registerUser(newUser));

        assertEquals("Email is already registered", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerUserRejectsDuplicateUsername() {
        User existingUser = new User(1L, "Existing User", "omkar123", "existing@example.com", "encodedPassword", Role.STUDENT);
        User newUser = new User(null, "Omkar Mishra", "omkar123", "new@example.com", "plainPassword", Role.STUDENT);
        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByUsername("omkar123")).thenReturn(Optional.of(existingUser));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.registerUser(newUser));

        assertEquals("Username is already taken", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void passwordMatchesDelegatesToEncoder() {
        String encodedPassword = "$2a$10$encodedPasswordValue";
        when(passwordEncoder.matches("plainPassword", encodedPassword)).thenReturn(true);

        boolean matches = userService.passwordMatches("plainPassword", encodedPassword);

        assertTrue(matches);
        verify(passwordEncoder).matches("plainPassword", encodedPassword);
    }

    @Test
    void passwordMatchesSupportsLegacyPlaintextPasswords() {
        boolean matches = userService.passwordMatches("plainPassword", "plainPassword");

        assertTrue(matches);
        verify(passwordEncoder, never()).matches(any(), any());
    }

    @Test
    void upgradePasswordIfNeededEncodesLegacyPassword() {
        User user = new User(1L, "Omkar Mishra", "omkar123", "omkar@example.com", "plainPassword", Role.STUDENT);
        when(passwordEncoder.encode("plainPassword")).thenReturn("encodedPassword");

        userService.upgradePasswordIfNeeded(user, "plainPassword");

        assertEquals("encodedPassword", user.getPassword());
        verify(userRepository).save(user);
    }
}
