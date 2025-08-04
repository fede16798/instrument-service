package com.example.instrumentservice.service;

import com.example.instrumentservice.domain.model.Instrument;

import java.util.List;

/**
 * Service contract for managing financial instruments. Implementations provide
 * methods for retrieving instruments, refreshing their quotes and initializing
 * the database with a predefined set of symbols.
 */
public interface InstrumentService {

    /**
     * Initializes the persistence store with a predefined set of instrument symbols.
     * Existing entries may be updated if the display name has changed.
     */
    void initPredefinedInstruments();

    /**
     * Returns all instruments currently stored. This list is expected to be
     * relatively small and static.
     *
     * @return a list of all instruments
     */
    List<Instrument> getAllInstruments();

    /**
     * Retrieves a single instrument by its symbol.
     *
     * @param symbol the ticker symbol
     * @return the instrument
     */
    Instrument getInstrumentBySymbol(String symbol);

    /**
     * Forces an update of the instrument's quote from the external API and
     * persists the updated entity.
     *
     * @param symbol the ticker symbol
     * @return the updated instrument
     */
    Instrument refreshQuote(String symbol);

    /**
     * Scheduled task to refresh quotes for all predefined instruments. Implementations
     * should invoke {@link #refreshQuote(String)} for each symbol.
     */
    void refreshAllQuotes();
}