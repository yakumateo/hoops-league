package com.hoopsleague.infrastructure.rest.dto;

import com.hoopsleague.domain.equipo.Posicion;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Cuerpo para actualizar a un jugador (HU-05). El documento no aparece: no es modificable.
 */
public record ActualizarJugadorRequest(
        @NotBlank String nombre,
        @NotBlank String apellido,
        @NotNull Posicion posicion,
        @Min(100) @Max(260) Integer alturaCm,
        @NotNull @Min(0) @Max(99) Integer dorsal) {
}
