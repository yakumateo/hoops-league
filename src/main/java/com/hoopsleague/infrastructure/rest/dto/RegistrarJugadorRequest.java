package com.hoopsleague.infrastructure.rest.dto;

import com.hoopsleague.domain.equipo.Posicion;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Cuerpo para dar de alta a un jugador (HU-03). El rango del dorsal (RN-03) y el de la altura se
 * validan aquí como formato → 400; la unicidad del dorsal la resuelve el dominio → 409.
 */
public record RegistrarJugadorRequest(
        @NotBlank String nombre,
        @NotBlank String apellido,
        @NotBlank String documento,
        @NotNull @Min(0) @Max(99) Integer dorsal,
        @NotNull Posicion posicion,
        @Min(100) @Max(260) Integer alturaCm) {
}
