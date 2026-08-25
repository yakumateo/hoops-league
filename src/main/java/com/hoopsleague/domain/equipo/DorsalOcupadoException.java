package com.hoopsleague.domain.equipo;

import com.hoopsleague.domain.shared.ExcepcionDeDominio;

/**
 * RN-03: el dorsal ya lo lleva otro jugador activo del mismo equipo. Se traduce
 * a HTTP 409: el estado actual del roster impide la operación.
 */
public class DorsalOcupadoException extends ExcepcionDeDominio {

    public DorsalOcupadoException(Dorsal dorsal) {
        super("dorsal-ocupado", "El dorsal %s ya está ocupado por un jugador activo".formatted(dorsal));
    }
}
