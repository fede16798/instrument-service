package com.example.instrumentservice.domain.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents an application user. Users can have multiple roles
 * and may mark instruments as favorites.
 */
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    /**
     * Stores the hashed password. The hashing is handled in the service layer
     * using a password encoder. The plain password is never persisted.
     */
    @Column(nullable = false)
    private String password;

    /**
     * Roles associated with the user. Eager fetching ensures the security subsystem
     * always has the roles available when loading user details.
     */
    @ElementCollection(targetClass = Role.class, fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role")
    private Set<Role> roles = new HashSet<>();

    /**
     * Many-to-many relationship between users and their favorite instruments. A join table
     * is used where the foreign key to instrument references the symbol.
     */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "favorites",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "instrument_symbol", referencedColumnName = "symbol"))
    private Set<Instrument> favorites = new HashSet<>();

    public User(String name, String email, String password, Set<Role> roles) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.roles = roles;
    }

    public void addFavorite(Instrument instrument) {
        this.favorites.add(instrument);
    }

    public void removeFavorite(Instrument instrument) {
        this.favorites.remove(instrument);
    }
}