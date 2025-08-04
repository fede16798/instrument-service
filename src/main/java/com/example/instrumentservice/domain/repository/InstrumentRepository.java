package com.example.instrumentservice.domain.repository;

import com.example.instrumentservice.domain.model.Instrument;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for instrument persistence. Primary key is the instrument symbol.
 */
public interface InstrumentRepository extends JpaRepository<Instrument, String> {
}