package com.omkar.internship.controller;

import com.omkar.internship.dto.AuthRequest;
import com.omkar.internship.dto.AuthResponse;
import com.omkar.internship.dto.ForgotPasswordRequest;
import com.omkar.internship.dto.ForgotPasswordResponse;
import com.omkar.internship.dto.ResetPasswordRequest;
import com.omkar.internship.dto.SimpleMessageResponse;
import com.omkar.internship.dto.UserResponse;
import com.omkar.internship.entity.User;
import com.omkar.internship.security.JwtUtil;
import com.omkar.internship.service.PasswordResetService;
import com.omkar.internship.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordResetService passwordResetService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@RequestBody User user) {
        try {
            return UserResponse.from(userService.registerUser(user));
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {

        User existingUser;
        try {
            existingUser = userService.getUserByEmail(request.getEmail());
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        // Basic password check
        if (!userService.passwordMatches(request.getPassword(), existingUser.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        userService.upgradePasswordIfNeeded(existingUser, request.getPassword());
        return new AuthResponse(
                jwtUtil.generateToken(existingUser),
                existingUser.getName(),
                existingUser.getUsername(),
                existingUser.getEmail(),
                existingUser.getRole()
        );
    }

    @PostMapping("/forgot-password")
    public ForgotPasswordResponse forgotPassword(@RequestBody ForgotPasswordRequest request) {
        return passwordResetService.requestReset(request == null ? null : request.getEmail());
    }

    @PostMapping("/reset-password")
    public SimpleMessageResponse resetPassword(@RequestBody ResetPasswordRequest request) {
        try {
            passwordResetService.resetPassword(
                    request == null ? null : request.getToken(),
                    request == null ? null : request.getNewPassword()
            );
            return new SimpleMessageResponse("Password updated successfully");
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }
}
