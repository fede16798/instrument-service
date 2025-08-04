package com.example.instrumentservice.service.impl;

import com.example.instrumentservice.domain.model.Instrument;
import com.example.instrumentservice.domain.model.User;
import com.example.instrumentservice.domain.repository.InstrumentRepository;
import com.example.instrumentservice.domain.repository.UserRepository;
import com.example.instrumentservice.exception.NotFoundException;
import com.example.instrumentservice.service.FavoriteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/**
 * Default implementation of {@link FavoriteService}. Persists favorites via the
 * {@link UserRepository} relationship and ensures referenced instruments exist.
 */
@Service
public class FavoriteServiceImpl implements FavoriteService {

    private final UserRepository userRepository;
    private final InstrumentRepository instrumentRepository;

    public FavoriteServiceImpl(UserRepository userRepository, InstrumentRepository instrumentRepository) {
        this.userRepository = userRepository;
        this.instrumentRepository = instrumentRepository;
    }

    @Override
    @Transactional
    public void addFavorite(String email, String symbol) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
        Instrument instrument = instrumentRepository.findById(symbol)
                .orElseThrow(() -> new NotFoundException("Instrument not found"));
        user.addFavorite(instrument);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void removeFavorite(String email, String symbol) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
        Instrument instrument = instrumentRepository.findById(symbol)
                .orElseThrow(() -> new NotFoundException("Instrument not found"));
        user.removeFavorite(instrument);
        userRepository.save(user);
    }

    @Override
    public Set<Instrument> listFavorites(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return user.getFavorites();
    }
}