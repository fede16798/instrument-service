package com.example.instrumentservice.service;

import com.example.instrumentservice.domain.model.Role;
import com.example.instrumentservice.domain.model.User;
import com.example.instrumentservice.domain.repository.UserRepository;
import com.example.instrumentservice.exception.NotFoundException;
import com.example.instrumentservice.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link UserServiceImpl}.
 */
public class UserServiceImplTest {

    private UserService userService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        userService = new UserServiceImpl(userRepository, passwordEncoder);
    }

    @Test
    public void testUpdateUser_UpdatesFields() {
        User user = new User();
        user.setId(1L);
        user.setName("John");
        user.setEmail("john@example.com");
        user.setPassword("encoded");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newPass")).thenReturn("newEncoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        User updated = userService.updateUser(1L, "Jane", "jane@example.com", "newPass", Set.of(Role.ADMIN));
        Assertions.assertEquals("Jane", updated.getName());
        Assertions.assertEquals("jane@example.com", updated.getEmail());
        Assertions.assertEquals("newEncoded", updated.getPassword());
        Assertions.assertTrue(updated.getRoles().contains(Role.ADMIN));
    }

    @Test
    public void testUpdateUser_UserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        Assertions.assertThrows(NotFoundException.class,
                () -> userService.updateUser(99L, null, null, null, null));
    }
}