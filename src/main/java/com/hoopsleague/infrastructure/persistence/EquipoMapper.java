package com.hoopsleague.infrastructure.persistence;

import com.hoopsleague.domain.equipo.Equipo;
import com.hoopsleague.domain.equipo.Jugador;
import com.hoopsleague.domain.equipo.JugadorSnapshot;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Traduce entre el agregado de dominio {@link Equipo} y su entidad JPA. Escrito a mano a
 * propósito: el mapper es el único lugar que conoce las dos formas, y mantenerlo explícito
 * evita sorpresas de una librería de mapeo.
 *
 * <p>Preserva el roster <b>completo</b> en ambos sentidos, incluidos los jugadores dados de
 * baja. Si filtrara por activos en algún punto, perdería historial en silencio.
 */
@Component
class EquipoMapper {

    /** Reconstituye el agregado desde la entidad, sin revalidar (los datos vienen de la base). */
    Equipo toDomain(EquipoEntity entity) {
        List<JugadorSnapshot> snapshots = entity.getJugadores().stream()
                .map(EquipoMapper::toSnapshot)
                .toList();
        return Equipo.reconstituir(entity.getId(), entity.getNombre(), entity.getCiudad(), snapshots);
    }

    /**
     * Vuelca el estado del agregado sobre la entidad. Si {@code existente} es null es un alta;
     * si no, reconcilia el roster en su sitio para no romper el ciclo de vida JPA ni perder las
     * bajas ya persistidas.
     */
    EquipoEntity toEntity(Equipo equipo, EquipoEntity existente) {
        EquipoEntity entity = existente != null ? existente : new EquipoEntity(equipo.id());
        entity.setNombre(equipo.nombre());
        entity.setCiudad(equipo.ciudad());

        Map<UUID, JugadorEntity> porId = entity.getJugadores().stream()
                .collect(Collectors.toMap(JugadorEntity::getId, j -> j));

        for (Jugador jugador : equipo.jugadores()) {
            JugadorEntity je = porId.get(jugador.id());
            if (je == null) {
                je = new JugadorEntity();
                je.setId(jugador.id());
                entity.addJugador(je);
            }
            volcar(jugador, je);
        }
        return entity;
    }

    private static void volcar(Jugador jugador, JugadorEntity je) {
        je.setNombre(jugador.nombre());
        je.setApellido(jugador.apellido());
        je.setDocumento(jugador.documento());
        je.setDorsal((short) jugador.dorsal().numero());
        je.setPosicion(jugador.posicion());
        je.setAlturaCm(jugador.alturaCm() == null ? null : jugador.alturaCm().shortValue());
        je.setActivo(jugador.estaActivo());
    }

    private static JugadorSnapshot toSnapshot(JugadorEntity je) {
        Integer altura = je.getAlturaCm() == null ? null : je.getAlturaCm().intValue();
        return new JugadorSnapshot(
                je.getId(), je.getNombre(), je.getApellido(), je.getDocumento(),
                je.getDorsal(), je.getPosicion(), altura, je.isActivo());
    }
}
