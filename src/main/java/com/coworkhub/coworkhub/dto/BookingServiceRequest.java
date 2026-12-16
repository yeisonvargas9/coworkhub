package com.coworkhub.coworkhub.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Un servicio adicional con su cantidad (al crear una reserva o al agregarlo despues). */
public record BookingServiceRequest(
        @NotNull(message = "El servicio es obligatorio") Long serviceId,
        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser al menos 1") Integer quantity) {
}
