package com.example.instrumentservice.api.dto;

import com.example.instrumentservice.domain.model.Role;

import java.util.HashSet;
import java.util.Set;

/**
 * Request payload for updating a user. All fields are optional; only provided fields
 * will be updated.
 */
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateUserRequest {
    private String name;
    private String email;
    private String password;
    private Set<Role> roles = new HashSet<>();
}