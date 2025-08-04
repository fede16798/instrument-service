package com.example.instrumentservice.service;

import com.example.instrumentservice.domain.model.Role;
import com.example.instrumentservice.domain.model.User;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Service contract for administrative user operations. Registration and login
 * are handled by {@link AuthService}; this service focuses on CRUD operations
 * available to administrators as well as updating the current user.
 */
public interface UserService {
    List<User> findAll();
    Optional<User> findById(Long id);
    User updateUser(Long id, String name, String email, String rawPassword, Set<Role> roles);
    void deleteUser(Long id);
}