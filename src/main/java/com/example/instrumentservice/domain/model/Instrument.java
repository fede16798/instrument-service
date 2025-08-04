package com.example.instrumentservice.domain.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Represents a financial instrument such as a stock. The primary key is the symbol
 * (e.g. AAPL for Apple Inc.). Additional fields capture the latest quote
 * returned by Alpha Vantage and the time at which the quote was last updated.
 */
@Entity
@Table(name = "instruments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Instrument {

    @Id
    @Column(length = 10)
    private String symbol;

    @Column(nullable = false)
    private String name;

    // Quote fields from Alpha Vantage GLOBAL_QUOTE endpoint
    private Double openPrice;
    private Double highPrice;
    private Double lowPrice;
    private Double price;
    private Long volume;
    private LocalDate latestTradingDay;
    private Double previousClose;
    private Double change;
    private String changePercent;

    private LocalDateTime lastUpdated;

    /**
     * Convenience constructor used when only the symbol and name are known.
     * Remaining fields will remain null until populated from the external API.
     *
     * @param symbol the instrument's ticker symbol
     * @param name   the display name
     */
    public Instrument(String symbol, String name) {
        this.symbol = symbol;
        this.name = name;
    }
}