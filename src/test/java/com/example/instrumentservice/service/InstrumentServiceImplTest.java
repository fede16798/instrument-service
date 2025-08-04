package com.example.instrumentservice.service;

import com.example.instrumentservice.domain.model.Instrument;
import com.example.instrumentservice.domain.repository.InstrumentRepository;
import com.example.instrumentservice.exception.NotFoundException;
import com.example.instrumentservice.infrastructure.client.AlphaVantageClient;
import com.example.instrumentservice.service.impl.InstrumentServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link InstrumentServiceImpl}. Focuses on retrieval and refresh
 * operations. The scheduled job is not tested here.
 */
public class InstrumentServiceImplTest {

    private InstrumentService instrumentService;
    @Mock
    private InstrumentRepository instrumentRepository;
    @Mock
    private AlphaVantageClient alphaVantageClient;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        instrumentService = new InstrumentServiceImpl(instrumentRepository, alphaVantageClient);
    }

    @Test
    public void testGetAllInstruments() {
        when(instrumentRepository.findAll()).thenReturn(List.of(new Instrument("AAPL", "Apple")));
        List<Instrument> result = instrumentService.getAllInstruments();
        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals("AAPL", result.get(0).getSymbol());
    }

    @Test
    public void testGetInstrumentBySymbol_NotFound() {
        when(instrumentRepository.findById(anyString())).thenReturn(Optional.empty());
        Assertions.assertThrows(NotFoundException.class, () -> instrumentService.getInstrumentBySymbol("UNK"));
    }

    @Test
    public void testRefreshQuote_UpdatesFields() {
        Instrument existing = new Instrument("AAPL", "Apple");
        Instrument updated = new Instrument("AAPL", "Apple");
        updated.setPrice(100.0);
        updated.setLastUpdated(LocalDateTime.now());
        when(instrumentRepository.findById("AAPL")).thenReturn(Optional.of(existing));
        when(alphaVantageClient.fetchGlobalQuote("AAPL")).thenReturn(updated);
        when(instrumentRepository.save(any(Instrument.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Instrument result = instrumentService.refreshQuote("AAPL");
        Assertions.assertEquals(100.0, result.getPrice());
    }

    @Test
    public void testRefreshQuote_InstrumentNotFound() {
        when(instrumentRepository.findById("UNK")).thenReturn(Optional.empty());
        Assertions.assertThrows(NotFoundException.class, () -> instrumentService.refreshQuote("UNK"));
    }
}