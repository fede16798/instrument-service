package com.example.instrumentservice.api;

import com.example.instrumentservice.api.dto.UpdateUserRequest;
import com.example.instrumentservice.api.dto.UserDto;
import com.example.instrumentservice.service.UserService;
import com.example.instrumentservice.domain.model.Role;
import com.example.instrumentservice.domain.model.User;
import com.example.instrumentservice.domain.repository.UserRepository;
import com.example.instrumentservice.api.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.ResponseEntity;

/**
 * Controller exposing CRUD operations for users. Admins can manage all users
 * while authenticated users can view and update their own profile.
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;

    public UserController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDto>> getAllUsers() {
        List<UserDto> dtos = userService.findAll().stream()
                .map(UserDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ofList(dtos));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDto>> getUser(@PathVariable Long id) {
        User user = userService.findById(id).orElseThrow(() -> new com.example.instrumentservice.exception.NotFoundException("User not found"));
        return ResponseEntity.ok(ApiResponse.of(UserDto.fromEntity(user)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDto>> updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        Set<Role> roles = request.getRoles() != null ? new java.util.HashSet<>(request.getRoles()) : null;
        User updated = userService.updateUser(id, request.getName(), request.getEmail(), request.getPassword(), roles);
        return ResponseEntity.ok(ApiResponse.of(UserDto.fromEntity(updated)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(Principal principal) {
        String email = principal.getName();
        User user = userRepository.findByEmail(email).orElseThrow(() -> new com.example.instrumentservice.exception.NotFoundException("User not found"));
        return ResponseEntity.ok(ApiResponse.of(UserDto.fromEntity(user)));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> updateCurrentUser(Principal principal, @Valid @RequestBody UpdateUserRequest request) {
        String email = principal.getName();
        User user = userRepository.findByEmail(email).orElseThrow(() -> new com.example.instrumentservice.exception.NotFoundException("User not found"));
        // Only allow updating name, email, password; ignore roles
        User updated = userService.updateUser(user.getId(), request.getName(), request.getEmail(), request.getPassword(), null);
        return ResponseEntity.ok(ApiResponse.of(UserDto.fromEntity(updated)));
    }
}