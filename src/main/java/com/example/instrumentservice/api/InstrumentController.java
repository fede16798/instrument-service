package com.example.instrumentservice.api;

import com.example.instrumentservice.api.dto.InstrumentDto;
import com.example.instrumentservice.service.InstrumentService;
import com.example.instrumentservice.domain.model.Instrument;
import com.example.instrumentservice.api.dto.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.http.ResponseEntity;
import java.util.stream.Collectors;

/**
 * REST controller exposing endpoints to list and retrieve financial instruments.
 */
@RestController
@RequestMapping("/instruments")
public class InstrumentController {
    private final InstrumentService instrumentService;

    public InstrumentController(InstrumentService instrumentService) {
        this.instrumentService = instrumentService;
    }

    /**
     * Returns all predefined instruments. Each instrument includes its last known quote
     * data which is periodically refreshed by a scheduled job.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<InstrumentDto>> getAll() {
        List<Instrument> instruments = instrumentService.getAllInstruments();
        List<InstrumentDto> dtos = instruments.stream()
                .map(InstrumentDto::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ofList(dtos));
    }

    /**
     * Returns detailed information for a single instrument by symbol.
     */
    @GetMapping("/{symbol}")
    public ResponseEntity<ApiResponse<InstrumentDto>> getBySymbol(@PathVariable("symbol") String symbol) {
        Instrument instrument = instrumentService.getInstrumentBySymbol(symbol);
        return ResponseEntity.ok(ApiResponse.of(InstrumentDto.fromEntity(instrument)));
    }
}