package com.hoopsleague.infrastructure.rest.dto;

import com.hoopsleague.domain.partido.EstadoPartido;
import com.hoopsleague.domain.partido.Marcador;
import com.hoopsleague.domain.partido.Partido;

import java.time.LocalDate;
import java.util.UUID;

/** Vista de un partido y su estado (HU-07/08). */
public record PartidoResponse(
        UUID id,
        UUID equipoLocalId,
        UUID equipoVisitanteId,
        LocalDate fecha,
        EstadoPartido estado,
        Integer puntosLocal,
        Integer puntosVisitante,
        String motivoSuspension) {

    public static PartidoResponse from(Partido partido) {
        Integer local = partido.marcador().map(Marcador::puntosLocal).orElse(null);
        Integer visitante = partido.marcador().map(Marcador::puntosVisitante).orElse(null);
        return new PartidoResponse(
                partido.id(), partido.equipoLocalId(), partido.equipoVisitanteId(), partido.fecha(),
                partido.estado(), local, visitante, partido.motivoSuspension().orElse(null));
    }
}
