package com.coworkhub.coworkhub.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** overageDiscount es un porcentaje entero: 20 significa 20 %. */
public record MembershipPlanRequest(
        @NotBlank(message = "El nombre del plan es obligatorio") String name,
        @NotNull(message = "Las horas incluidas por mes son obligatorias")
        @Min(value = 0, message = "Las horas incluidas no pueden ser negativas") Integer includedHoursPerMonth,
        @NotNull(message = "El descuento por excedente es obligatorio")
        @Min(value = 0, message = "El descuento debe estar entre 0 y 100")
        @Max(value = 100, message = "El descuento debe estar entre 0 y 100") Integer overageDiscount,
        @NotNull(message = "El maximo de reservas activas es obligatorio")
        @Min(value = 1, message = "El maximo de reservas activas debe ser al menos 1") Integer maxActiveBookings) {
}
