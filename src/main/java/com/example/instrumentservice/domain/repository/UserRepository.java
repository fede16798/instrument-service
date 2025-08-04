package com.example.instrumentservice.domain.repository;

import com.example.instrumentservice.domain.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * Spring Data repository for users. This interface acts as the output port in the clean
 * architecture, allowing the application layer to remain agnostic of JPA specifics.
 */
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}