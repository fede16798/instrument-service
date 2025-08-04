package com.example.instrumentservice.api.dto;

import com.example.instrumentservice.domain.model.Role;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Data transfer object representing a user in API responses. Hides the password
 * and exposes only relevant fields.
 */
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String name;
    private String email;
    private Set<Role> roles;
    private Set<String> favorites;

    public static UserDto fromEntity(com.example.instrumentservice.domain.model.User user) {
        Set<String> favSymbols = user.getFavorites().stream()
                .map(com.example.instrumentservice.domain.model.Instrument::getSymbol)
                .collect(Collectors.toSet());
        return new UserDto(user.getId(), user.getName(), user.getEmail(), user.getRoles(), favSymbols);
    }
}