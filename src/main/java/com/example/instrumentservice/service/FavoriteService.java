package com.example.instrumentservice.service;

import com.example.instrumentservice.domain.model.Instrument;

import java.util.Set;

/**
 * Service contract for managing a user's favorite instruments. Implementations
 * should encapsulate the logic for adding, removing and listing favorites.
 */
public interface FavoriteService {

    /**
     * Adds the given instrument to the user's list of favorites.
     *
     * @param email  the user's email
     * @param symbol the instrument symbol
     */
    void addFavorite(String email, String symbol);

    /**
     * Removes the given instrument from the user's list of favorites.
     *
     * @param email  the user's email
     * @param symbol the instrument symbol
     */
    void removeFavorite(String email, String symbol);

    /**
     * Lists all favorite instruments for the given user.
     *
     * @param email the user's email
     * @return a set of instruments
     */
    Set<Instrument> listFavorites(String email);
}