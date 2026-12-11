package com.coworkhub.coworkhub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Registra un miembro y, a la vez, su cuenta de usuario con rol MEMBER. */
public record MemberCreateRequest(
        @NotBlank(message = "El documento es obligatorio") String documentNumber,
        @NotBlank(message = "El nombre completo es obligatorio") String fullName,
        @NotBlank(message = "El email es obligatorio") @Email(message = "El email no tiene un formato válido") String email,
        @NotNull(message = "El plan es obligatorio") Long planId,
        @NotBlank(message = "El usuario es obligatorio") String username,
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String password) {
}
