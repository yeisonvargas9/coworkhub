package com.coworkhub.coworkhub.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

/** Datos para crear una reserva. services es opcional. Las fechas van como 2030-06-03T10:00:00. */
public record BookingCreateRequest(
        @NotNull(message = "La sala es obligatoria") Long roomId,
        @NotNull(message = "El miembro es obligatorio") Long memberId,
        @NotNull(message = "La hora de inicio es obligatoria") LocalDateTime startTime,
        @NotNull(message = "La hora de fin es obligatoria") LocalDateTime endTime,
        @NotNull(message = "El número de asistentes es obligatorio")
        @Min(value = 1, message = "Debe haber al menos 1 asistente") Integer attendees,
        @Valid List<BookingServiceRequest> services) {
}
