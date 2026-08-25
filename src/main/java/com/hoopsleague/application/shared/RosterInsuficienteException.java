package com.hoopsleague.application.shared;

import com.hoopsleague.domain.shared.ExcepcionDeDominio;

import java.util.UUID;

/**
 * RN-05: alguno de los equipos no llega al mínimo de jugadores activos para programar el
 * partido. Los datos son válidos pero rompen una regla de negocio → HTTP 422.
 */
public class RosterInsuficienteException extends ExcepcionDeDominio {

    public RosterInsuficienteException(UUID equipoId, int activos, int minimo) {
        super("roster-insuficiente",
                "El equipo %s tiene %d jugadores activos; se necesitan al menos %d".formatted(equipoId, activos, minimo));
    }
}
