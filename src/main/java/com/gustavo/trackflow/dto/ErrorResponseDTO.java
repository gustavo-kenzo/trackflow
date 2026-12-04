package com.gustavo.trackflow.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;
import java.util.List;

public record ErrorResponseDTO(
        Integer code,
        String message,
        List<FieldError> fields,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXXX", timezone = "GMT-3")
        Instant timestamp) {
    public ErrorResponseDTO(Integer code, String message, List<FieldError> fields) {
        this(code, message, fields, Instant.now());
    }
}
