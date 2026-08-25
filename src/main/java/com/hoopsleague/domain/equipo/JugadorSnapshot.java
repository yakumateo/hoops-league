package com.hoopsleague.domain.equipo;

import java.util.UUID;

/**
 * Estado plano de un {@link Jugador} tal como vive en la base. Es la puerta por la que la
 * capa de persistencia (Fase 4a) reconstituye un jugador sin tocar el constructor interno de
 * {@link Jugador}: el mapper arma snapshots y {@link Equipo#reconstituir} los convierte en
 * entidades del agregado. Fuera del proceso de reconstitución no tiene otro uso.
 */
public record JugadorSnapshot(
        UUID id,
        String nombre,
        String apellido,
        String documento,
        int dorsal,
        Posicion posicion,
        Integer alturaCm,
        boolean activo) {
}
