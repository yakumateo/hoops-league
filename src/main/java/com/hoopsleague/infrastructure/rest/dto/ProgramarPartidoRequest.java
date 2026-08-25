package com.hoopsleague.infrastructure.rest.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Cuerpo para programar un partido (HU-07). No se valida aquí que la fecha sea futura: RN-06 es
 * una regla de negocio (fecha en el pasado → 422), no un error de formato.
 */
public record ProgramarPartidoRequest(
        @NotNull UUID equipoLocalId,
        @NotNull UUID equipoVisitanteId,
        @NotNull LocalDate fecha) {
}
