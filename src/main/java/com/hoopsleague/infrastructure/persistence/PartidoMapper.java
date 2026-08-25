package com.hoopsleague.infrastructure.persistence;

import com.hoopsleague.domain.partido.Marcador;
import com.hoopsleague.domain.partido.Partido;
import com.hoopsleague.domain.partido.PartidoSnapshot;
import org.springframework.stereotype.Component;

/** Traduce entre el agregado {@link Partido} y su entidad JPA, a mano. */
@Component
class PartidoMapper {

    Partido toDomain(PartidoEntity entity) {
        Marcador marcador = (entity.getPuntosLocal() != null && entity.getPuntosVisitante() != null)
                ? new Marcador(entity.getPuntosLocal(), entity.getPuntosVisitante())
                : null;
        return Partido.reconstituir(new PartidoSnapshot(
                entity.getId(),
                entity.getEquipoLocalId(),
                entity.getEquipoVisitanteId(),
                entity.getFecha(),
                entity.getEstado(),
                marcador,
                entity.getMotivoSuspension()));
    }

    PartidoEntity toEntity(Partido partido, PartidoEntity existente) {
        PartidoEntity entity = existente != null ? existente : new PartidoEntity();
        entity.setId(partido.id());
        entity.setEquipoLocalId(partido.equipoLocalId());
        entity.setEquipoVisitanteId(partido.equipoVisitanteId());
        entity.setFecha(partido.fecha());
        entity.setEstado(partido.estado());
        entity.setPuntosLocal(partido.marcador().map(Marcador::puntosLocal).orElse(null));
        entity.setPuntosVisitante(partido.marcador().map(Marcador::puntosVisitante).orElse(null));
        entity.setMotivoSuspension(partido.motivoSuspension().orElse(null));
        return entity;
    }
}
