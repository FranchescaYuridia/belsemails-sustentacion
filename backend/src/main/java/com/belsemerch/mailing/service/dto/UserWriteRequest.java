package com.belsemerch.mailing.service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserWriteRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede pasar de 100 caracteres")
        String userName,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido")
        @Size(max = 200, message = "El correo no puede pasar de 200 caracteres")
        String email,

        @Size(max = 72, message = "La contraseña no puede pasar de 72 caracteres")
        String password,

        @NotBlank(message = "El rol es obligatorio")
        String roleName,

        Boolean active
) {
}
