package com.hoopsleague.domain.partido;

import com.hoopsleague.domain.shared.ExcepcionDeDominio;

/**
 * RN-08 y máquina de estados: la acción no es válida desde el estado actual del
 * partido. El estado del recurso impide la operación → HTTP 409.
 */
public class TransicionNoPermitidaException extends ExcepcionDeDominio {

    public TransicionNoPermitidaException(EstadoPartido actual, String accion) {
        super("transicion-no-permitida", "No se puede %s un partido en estado %s".formatted(accion, actual));
    }
}
