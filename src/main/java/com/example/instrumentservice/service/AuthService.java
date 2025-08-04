package com.example.instrumentservice.service;

/**
 * Service contract for authentication related operations. Implementations are
 * responsible for registering new users and authenticating existing users. On
 * success a JSON Web Token (JWT) should be returned which clients can use
 * to authorize subsequent requests.
 */
public interface AuthService {

    /**
     * Registers a new user with the given data. Implementations should validate
     * that the email does not already exist and persist the new user.
     *
     * @param name     the display name
     * @param email    the unique email/username
     * @param password the raw password; implementations must hash it before storing
     * @return a signed JWT for the newly created user
     */
    String register(String name, String email, String password);

    /**
     * Authenticates a user using the provided credentials. Implementations must
     * verify the password. If successful a JWT is returned.
     *
     * @param email    the email/username
     * @param password the raw password
     * @return a signed JWT
     */
    String login(String email, String password);
}