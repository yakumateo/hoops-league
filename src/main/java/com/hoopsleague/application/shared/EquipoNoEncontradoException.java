package com.hoopsleague.application.shared;

import com.hoopsleague.domain.shared.ExcepcionDeDominio;

import java.util.UUID;

/** No existe un equipo con ese identificador. Se traduce a HTTP 404. */
public class EquipoNoEncontradoException extends ExcepcionDeDominio {

    public EquipoNoEncontradoException(UUID equipoId) {
        super("equipo-no-encontrado", "No existe un equipo con id %s".formatted(equipoId));
    }
}
