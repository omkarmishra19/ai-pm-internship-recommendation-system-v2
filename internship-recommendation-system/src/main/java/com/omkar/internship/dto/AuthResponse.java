package com.omkar.internship.dto;

import com.omkar.internship.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String name;
    private String username;
    private String email;
    private Role role;
}
