package com.hoopsleague.infrastructure.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Cuerpo para registrar un equipo (HU-01). */
public record CrearEquipoRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 100) String ciudad) {
}
