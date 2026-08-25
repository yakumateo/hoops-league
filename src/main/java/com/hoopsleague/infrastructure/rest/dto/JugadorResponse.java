package com.hoopsleague.infrastructure.rest.dto;

import com.hoopsleague.domain.equipo.Jugador;
import com.hoopsleague.domain.equipo.Posicion;

import java.util.UUID;

/** Vista de un jugador del roster (HU-03/04/05). */
public record JugadorResponse(
        UUID id,
        String nombre,
        String apellido,
        String documento,
        int dorsal,
        Posicion posicion,
        Integer alturaCm,
        boolean activo) {

    public static JugadorResponse from(Jugador jugador) {
        return new JugadorResponse(
                jugador.id(), jugador.nombre(), jugador.apellido(), jugador.documento(),
                jugador.dorsal().numero(), jugador.posicion(), jugador.alturaCm(), jugador.estaActivo());
    }
}
