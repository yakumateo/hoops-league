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

    /**
     * Respaldo de concurrencia: dos altas simultáneas con el mismo dorsal pasan la verificación
     * en memoria y una revienta contra el índice parcial de Postgres. El adaptador la traduce
     * aquí sin conocer el dorsal exacto que colisionó.
     */
    public DorsalOcupadoException() {
        super("dorsal-ocupado", "El dorsal ya está ocupado por un jugador activo del equipo");
    }
}
