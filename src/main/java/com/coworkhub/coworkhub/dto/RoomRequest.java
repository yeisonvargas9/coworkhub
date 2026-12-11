package com.coworkhub.coworkhub.dto;

import com.coworkhub.coworkhub.enums.RoomType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Set;

/** active es opcional (si no se envia, la sala queda activa). equipmentIds tambien es opcional. */
public record RoomRequest(
        @NotBlank(message = "El nombre de la sala es obligatorio") String name,
        @NotNull(message = "El tipo de sala es obligatorio") RoomType type,
        @NotNull(message = "La capacidad es obligatoria")
        @Min(value = 1, message = "La capacidad debe ser al menos 1") Integer capacity,
        @NotNull(message = "La tarifa por hora es obligatoria")
        @DecimalMin(value = "0.01", message = "La tarifa por hora debe ser mayor que 0") BigDecimal hourlyRate,
        Boolean active,
        @NotNull(message = "La sede es obligatoria") Long locationId,
        Set<Long> equipmentIds) {
}
