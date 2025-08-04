package com.example.instrumentservice.service.impl;

import com.example.instrumentservice.domain.model.Role;
import com.example.instrumentservice.domain.model.User;
import com.example.instrumentservice.domain.repository.UserRepository;
import com.example.instrumentservice.exception.NotFoundException;
import com.example.instrumentservice.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Default implementation of {@link UserService}. Allows administrators to query,
 * update and delete users. Passwords are re‑hashed when updated.
 */
@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    @Transactional
    public User updateUser(Long id, String name, String email, String rawPassword, Set<Role> roles) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));
        if (name != null) user.setName(name);
        if (email != null) user.setEmail(email);
        if (rawPassword != null && !rawPassword.isBlank()) {
            user.setPassword(passwordEncoder.encode(rawPassword));
        }
        if (roles != null && !roles.isEmpty()) {
            user.setRoles(roles);
        }
        return userRepository.save(user);
    }

    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}