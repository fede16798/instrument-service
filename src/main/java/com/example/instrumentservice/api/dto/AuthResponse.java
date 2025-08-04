package com.example.instrumentservice.api.dto;

/**
 * Response payload returned after successful authentication or registration. Contains
 * the JWT token that must be used in subsequent requests.
 */
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
}