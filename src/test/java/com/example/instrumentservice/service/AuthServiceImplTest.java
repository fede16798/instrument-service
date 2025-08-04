package com.example.instrumentservice.service;

import com.example.instrumentservice.domain.model.Role;
import com.example.instrumentservice.domain.model.User;
import com.example.instrumentservice.domain.repository.UserRepository;
import com.example.instrumentservice.exception.AlreadyExistsException;
import com.example.instrumentservice.exception.BadRequestException;
import com.example.instrumentservice.infrastructure.security.JwtService;
import com.example.instrumentservice.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AuthServiceImpl}. The tests verify user registration
 * and login flows, including error scenarios.
 */
public class AuthServiceImplTest {

    private AuthService authService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthServiceImpl(userRepository, passwordEncoder, authenticationManager, jwtService);
    }

    @Test
    public void testRegister_Success() {
        // given
        when(userRepository.existsByEmail("user@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("encoded");
        when(jwtService.generateToken(any(User.class))).thenReturn("jwt");
        // capture saved user
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        // when
        String token = authService.register("John", "user@example.com", "password");

        // then
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        Assertions.assertEquals("John", saved.getName());
        Assertions.assertEquals("user@example.com", saved.getEmail());
        Assertions.assertEquals("jwt", token);
        Assertions.assertTrue(saved.getRoles().contains(Role.USER));
    }

    @Test
    public void testRegister_EmailExists() {
        when(userRepository.existsByEmail("taken@example.com")).thenReturn(true);
        Assertions.assertThrows(AlreadyExistsException.class,
                () -> authService.register("Jane", "taken@example.com", "pass"));
    }

    @Test
    public void testLogin_Success() {
        User user = new User();
        user.setEmail("user@example.com");
        user.setPassword("encoded");
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("jwt");

        // mock authentication manager to not throw
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(mock(Authentication.class));

        String token = authService.login("user@example.com", "password");
        Assertions.assertEquals("jwt", token);
    }

    @Test
    public void testLogin_InvalidCredentials() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(mock(AuthenticationException.class));
        Assertions.assertThrows(BadRequestException.class, () -> authService.login("user@example.com", "wrong"));
    }
}