package com.bank.customerservice.dto;

import jakarta.validation.constraints.NotBlank;

public record ClientRequest(

        @NotBlank(message = "Nombre es obligatorio")
        String name,

        String address,

        String phone,

        @NotBlank(message = "Contraseña es obligatoria")
        String password,

        Boolean status
) {
}
