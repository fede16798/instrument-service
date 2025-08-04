package com.example.instrumentservice.service.impl;

import com.example.instrumentservice.domain.model.Instrument;
import com.example.instrumentservice.domain.repository.InstrumentRepository;
import com.example.instrumentservice.exception.NotFoundException;
import com.example.instrumentservice.infrastructure.client.AlphaVantageClient;
import com.example.instrumentservice.service.InstrumentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Implementation of {@link InstrumentService} that persists instruments via
 * {@link InstrumentRepository} and fetches quotes from the external Alpha Vantage
 * API. Results are cached to reduce the number of API calls.
 */
@Service
@CacheConfig(cacheNames = "instruments")
public class InstrumentServiceImpl implements InstrumentService {

    private static final Logger logger = LoggerFactory.getLogger(InstrumentServiceImpl.class);

    private final InstrumentRepository instrumentRepository;
    private final AlphaVantageClient alphaVantageClient;

    // Predefined list of symbols and their names
    private static final Map<String, String> PREDEFINED_SYMBOLS = Map.ofEntries(
            Map.entry("AAPL", "Apple Inc."),
            Map.entry("MSFT", "Microsoft Corp."),
            Map.entry("GOOGL", "Alphabet Inc."),
            Map.entry("AMZN", "Amazon.com Inc."),
            Map.entry("META", "Meta Platforms Inc."),
            Map.entry("TSLA", "Tesla Inc."),
            Map.entry("JPM", "JPMorgan Chase & Co."),
            Map.entry("V", "Visa Inc."),
            Map.entry("PG", "Procter & Gamble Co."),
            Map.entry("JNJ", "Johnson & Johnson"),
            Map.entry("WMT", "Walmart Inc."),
            Map.entry("BAC", "Bank of America Corp."),
            Map.entry("KO", "Coca-Cola Co."),
            Map.entry("DIS", "Walt Disney Co."),
            Map.entry("NFLX", "Netflix Inc."),
            Map.entry("INTC", "Intel Corp."),
            Map.entry("VZ", "Verizon Communications Inc."),
            Map.entry("T", "AT&T Inc."),
            Map.entry("PFE", "Pfizer Inc."),
            Map.entry("MRK", "Merck & Co. Inc.")
    );

    public InstrumentServiceImpl(InstrumentRepository instrumentRepository, AlphaVantageClient alphaVantageClient) {
        this.instrumentRepository = instrumentRepository;
        this.alphaVantageClient = alphaVantageClient;
    }

    @Override
    @PostConstruct
    public void initPredefinedInstruments() {
        PREDEFINED_SYMBOLS.forEach((symbol, name) -> {
            instrumentRepository.findById(symbol).ifPresentOrElse(
                    instrument -> {
                        // instrument exists; update its name if changed
                        if (!Objects.equals(instrument.getName(), name)) {
                            instrument.setName(name);
                            instrumentRepository.save(instrument);
                        }
                    },
                    () -> {
                        Instrument instrument = new Instrument(symbol, name);
                        instrumentRepository.save(instrument);
                    }
            );
        });
    }

    @Override
    public List<Instrument> getAllInstruments() {
        return instrumentRepository.findAll();
    }

    @Override
    public Instrument getInstrumentBySymbol(String symbol) {
        return instrumentRepository.findById(symbol)
                .orElseThrow(() -> new NotFoundException("Instrument not found: " + symbol));
    }

    @Override
    @Transactional
    public Instrument refreshQuote(String symbol) {
        Instrument existing = instrumentRepository.findById(symbol)
                .orElseThrow(() -> new NotFoundException("Instrument not found: " + symbol));
        Instrument updated = alphaVantageClient.fetchGlobalQuote(symbol);
        if (updated != null) {
            existing.setOpenPrice(updated.getOpenPrice());
            existing.setHighPrice(updated.getHighPrice());
            existing.setLowPrice(updated.getLowPrice());
            existing.setPrice(updated.getPrice());
            existing.setVolume(updated.getVolume());
            existing.setLatestTradingDay(updated.getLatestTradingDay());
            existing.setPreviousClose(updated.getPreviousClose());
            existing.setChange(updated.getChange());
            existing.setChangePercent(updated.getChangePercent());
            existing.setLastUpdated(updated.getLastUpdated());
            return instrumentRepository.save(existing);
        }
        return existing;
    }

    @Override
    @Scheduled(fixedRate = 300000) // 5 minutes
    public void refreshAllQuotes() {
        PREDEFINED_SYMBOLS.keySet().forEach(symbol -> {
            try {
                refreshQuote(symbol);
                logger.info("Updated quote for {}", symbol);
            } catch (Exception ex) {
                logger.warn("Failed to update quote for {}: {}", symbol, ex.getMessage());
            }
        });
    }
}