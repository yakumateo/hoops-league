package com.hoopsleague.application.shared;

import com.hoopsleague.domain.shared.ExcepcionDeDominio;

import java.util.UUID;

/** No existe un partido con ese identificador. Se traduce a HTTP 404. */
public class PartidoNoEncontradoException extends ExcepcionDeDominio {

    public PartidoNoEncontradoException(UUID partidoId) {
        super("partido-no-encontrado", "No existe un partido con id %s".formatted(partidoId));
    }
}
