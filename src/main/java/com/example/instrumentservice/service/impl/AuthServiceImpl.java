package com.example.instrumentservice.service.impl;

import com.example.instrumentservice.domain.model.Role;
import com.example.instrumentservice.domain.model.User;
import com.example.instrumentservice.domain.repository.UserRepository;
import com.example.instrumentservice.exception.AlreadyExistsException;
import com.example.instrumentservice.exception.BadRequestException;
import com.example.instrumentservice.service.AuthService;
import com.example.instrumentservice.infrastructure.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;

/**
 * Default implementation of {@link AuthService} that persists users via a
 * {@link UserRepository} and issues JWTs via {@link JwtService}. It relies on
 * Spring Security's {@link AuthenticationManager} to verify credentials during
 * login.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager,
                           JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    public String register(String name, String email, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new AlreadyExistsException("The email is already registered");
        }
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRoles(new HashSet<>());
        user.getRoles().add(Role.USER);
        userRepository.save(user);
        return jwtService.generateToken(user);
    }

    @Override
    public String login(String email, String password) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
        } catch (AuthenticationException ex) {
            throw new BadRequestException("Invalid credentials");
        }
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User with email " + email + " not found"));
        return jwtService.generateToken(user);
    }
}