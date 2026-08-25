package com.hoopsleague.domain.equipo;

import com.hoopsleague.domain.shared.ExcepcionDeDominio;

import java.util.UUID;

/**
 * No existe un jugador activo con ese identificador en el roster. Se traduce a
 * HTTP 404.
 */
public class JugadorNoEncontradoException extends ExcepcionDeDominio {

    public JugadorNoEncontradoException(UUID jugadorId) {
        super("jugador-no-encontrado", "No hay un jugador activo con id %s en el equipo".formatted(jugadorId));
    }
}
