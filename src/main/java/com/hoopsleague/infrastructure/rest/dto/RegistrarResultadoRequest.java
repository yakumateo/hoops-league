package com.hoopsleague.infrastructure.rest.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Cuerpo para registrar el resultado (HU-08). La no-negatividad (RN-12) y el no-empate (RN-07)
 * los hace cumplir el value object {@code Marcador}, no una anotación: son reglas del dominio.
 */
public record RegistrarResultadoRequest(
        @NotNull Integer puntosLocal,
        @NotNull Integer puntosVisitante) {
}
