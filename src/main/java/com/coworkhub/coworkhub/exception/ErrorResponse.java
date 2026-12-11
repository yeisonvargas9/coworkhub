package com.coworkhub.coworkhub.exception;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Cuerpo unico de todos los errores de la API.
 * codigo = la regla violada (ej. RN-01) o el tipo de error (ej. NOT_FOUND).
 */
public record ErrorResponse(String error, String codigo, String timestamp) {

    public static ErrorResponse of(String error, String codigo) {
        return new ErrorResponse(error, codigo, Instant.now().truncatedTo(ChronoUnit.SECONDS).toString());
    }
}
