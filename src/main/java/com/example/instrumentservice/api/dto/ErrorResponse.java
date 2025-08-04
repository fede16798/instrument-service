package com.example.instrumentservice.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a standardized error response payload. When an error occurs, the
 * API returns this structure instead of the normal {@link ApiResponse}. The
 * {@code message} field conveys what went wrong and the {@code code}
 * corresponds to the HTTP status.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    private int code;
    private String message;
}