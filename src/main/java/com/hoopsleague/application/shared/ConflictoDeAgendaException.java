package com.hoopsleague.application.shared;

import com.hoopsleague.domain.shared.ExcepcionDeDominio;

import java.time.LocalDate;
import java.util.UUID;

/**
 * RN-02: uno de los equipos ya tiene un partido esa fecha. El estado de la agenda impide
 * programar otro → HTTP 409.
 */
public class ConflictoDeAgendaException extends ExcepcionDeDominio {

    public ConflictoDeAgendaException(UUID equipoId, LocalDate fecha) {
        super("conflicto-de-agenda",
                "El equipo %s ya tiene un partido el %s".formatted(equipoId, fecha));
    }
}
