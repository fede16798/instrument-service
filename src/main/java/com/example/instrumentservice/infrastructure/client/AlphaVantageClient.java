package com.example.instrumentservice.infrastructure.client;

import com.example.instrumentservice.domain.model.Instrument;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Client responsible for communicating with the Alpha Vantage API. Uses Spring's WebClient
 * to perform asynchronous HTTP requests and Jackson's ObjectMapper for parsing.
 */
@Component
public class AlphaVantageClient {

    private static final Logger logger = LoggerFactory.getLogger(AlphaVantageClient.class);

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;

    public AlphaVantageClient(@Value("${alpha-vantage.api-key}") String apiKey) {
        this.apiKey = apiKey;
        this.webClient = WebClient.builder()
                .baseUrl("https://www.alphavantage.co")
                .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Fetches the current quote for a given symbol from Alpha Vantage. If the call fails
     * or the response is malformed, null is returned.
     *
     * @param symbol the ticker symbol to query
     * @return an Instrument object populated with the latest quote or null
     */
    public Instrument fetchGlobalQuote(String symbol) {
        try {
            String uri = String.format("/query?function=GLOBAL_QUOTE&symbol=%s&apikey=%s", symbol, apiKey);
            System.out.println(uri);
            Mono<String> responseMono = webClient.get().uri(uri)
                    .retrieve()
                    .bodyToMono(String.class);
            String body = responseMono.block();
            if (body == null) {
                return null;
            }

            System.out.println(body);
            JsonNode root = objectMapper.readTree(body);
            JsonNode quote = root.path("Global Quote");
            if (quote.isMissingNode()) {
                logger.warn("No Global Quote found for symbol {}", symbol);
                return null;
            }
            Instrument instrument = new Instrument();
            instrument.setSymbol(symbol);
            instrument.setName(symbol); // name will be set externally if known
            instrument.setOpenPrice(parseDouble(quote.path("02. open").asText()));
            instrument.setHighPrice(parseDouble(quote.path("03. high").asText()));
            instrument.setLowPrice(parseDouble(quote.path("04. low").asText()));
            instrument.setPrice(parseDouble(quote.path("05. price").asText()));
            instrument.setVolume(parseLong(quote.path("06. volume").asText()));
            instrument.setLatestTradingDay(parseDate(quote.path("07. latest trading day").asText()));
            instrument.setPreviousClose(parseDouble(quote.path("08. previous close").asText()));
            instrument.setChange(parseDouble(quote.path("09. change").asText()));
            instrument.setChangePercent(quote.path("10. change percent").asText());
            instrument.setLastUpdated(LocalDateTime.now());
            return instrument;
        } catch (IOException e) {
            logger.error("Error parsing response from Alpha Vantage", e);
            return null;
        } catch (Exception ex) {
            logger.error("Unexpected error fetching quote from Alpha Vantage", ex);
            return null;
        }
    }

    private Double parseDouble(String value) {
        try {
            if (value == null || value.isBlank()) return null;
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Long parseLong(String value) {
        try {
            if (value == null || value.isBlank()) return null;
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDate parseDate(String value) {
        try {
            if (value == null || value.isBlank()) return null;
            return LocalDate.parse(value);
        } catch (Exception e) {
            return null;
        }
    }
}