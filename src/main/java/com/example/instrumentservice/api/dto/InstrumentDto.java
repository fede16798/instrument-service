package com.example.instrumentservice.api.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Data transfer object for returning instrument information via API. Mirrors the
 * Instrument entity but excludes internal JPA annotations.
 */
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InstrumentDto {
    private String symbol;
    private String name;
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

    public static InstrumentDto fromEntity(com.example.instrumentservice.domain.model.Instrument instrument) {
        return new InstrumentDto(
                instrument.getSymbol(),
                instrument.getName(),
                instrument.getOpenPrice(),
                instrument.getHighPrice(),
                instrument.getLowPrice(),
                instrument.getPrice(),
                instrument.getVolume(),
                instrument.getLatestTradingDay(),
                instrument.getPreviousClose(),
                instrument.getChange(),
                instrument.getChangePercent(),
                instrument.getLastUpdated()
        );
    }
}