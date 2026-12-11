package com.coworkhub.coworkhub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Actualiza solo nombre, email y plan (el documento y el usuario no cambian). */
public record MemberUpdateRequest(
        @NotBlank(message = "El nombre completo es obligatorio") String fullName,
        @NotBlank(message = "El email es obligatorio") @Email(message = "El email no tiene un formato válido") String email,
        @NotNull(message = "El plan es obligatorio") Long planId) {
}
