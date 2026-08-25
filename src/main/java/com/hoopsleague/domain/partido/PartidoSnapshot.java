package com.hoopsleague.domain.partido;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Estado plano de un {@link Partido} tal como vive en la base. Es la puerta por la que la
 * persistencia lo reconstituye sin tocar su constructor interno. El {@code marcador} y el
 * {@code motivoSuspension} pueden ser null según el estado del partido.
 */
public record PartidoSnapshot(
        UUID id,
        UUID equipoLocalId,
        UUID equipoVisitanteId,
        LocalDate fecha,
        EstadoPartido estado,
        Marcador marcador,
        String motivoSuspension) {
}
