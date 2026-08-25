package com.hoopsleague.domain.equipo;

import com.hoopsleague.domain.shared.ExcepcionDeDominio;

/**
 * RN-04: el roster ya alcanzó el máximo de jugadores activos. Se traduce a
 * HTTP 409: el estado actual del roster impide la operación.
 */
public class RosterCompletoException extends ExcepcionDeDominio {

    public RosterCompletoException(int maximo) {
        super("roster-completo", "El roster ya tiene el máximo de %d jugadores activos".formatted(maximo));
    }
}
