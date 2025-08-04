package com.example.instrumentservice.service;

import com.example.instrumentservice.domain.model.Instrument;
import com.example.instrumentservice.domain.model.User;
import com.example.instrumentservice.domain.repository.InstrumentRepository;
import com.example.instrumentservice.domain.repository.UserRepository;
import com.example.instrumentservice.exception.NotFoundException;
import com.example.instrumentservice.service.impl.FavoriteServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link FavoriteServiceImpl}.
 */
public class FavoriteServiceImplTest {

    private FavoriteService favoriteService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private InstrumentRepository instrumentRepository;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        favoriteService = new FavoriteServiceImpl(userRepository, instrumentRepository);
    }

    @Test
    public void testAddFavorite_Success() {
        User user = new User();
        user.setEmail("user@example.com");
        user.setFavorites(new HashSet<>());
        Instrument instrument = new Instrument("AAPL", "Apple");
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(instrumentRepository.findById("AAPL")).thenReturn(Optional.of(instrument));

        favoriteService.addFavorite("user@example.com", "AAPL");
        verify(userRepository).save(user);
        Assertions.assertTrue(user.getFavorites().contains(instrument));
    }

    @Test
    public void testAddFavorite_UserNotFound() {
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());
        Assertions.assertThrows(NotFoundException.class, () -> favoriteService.addFavorite("unknown@example.com", "AAPL"));
    }

    @Test
    public void testRemoveFavorite_Success() {
        User user = new User();
        Instrument instrument = new Instrument("AAPL", "Apple");
        user.setFavorites(new HashSet<>(Set.of(instrument)));
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(instrumentRepository.findById("AAPL")).thenReturn(Optional.of(instrument));
        favoriteService.removeFavorite("user@example.com", "AAPL");
        verify(userRepository).save(user);
        Assertions.assertFalse(user.getFavorites().contains(instrument));
    }

    @Test
    public void testListFavorites() {
        Instrument instrument = new Instrument("AAPL", "Apple");
        User user = new User();
        user.setFavorites(new HashSet<>(Set.of(instrument)));
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        Set<Instrument> result = favoriteService.listFavorites("user@example.com");
        Assertions.assertEquals(1, result.size());
    }
}