package com.hoopsleague.application.shared;

import com.hoopsleague.domain.shared.ExcepcionDeDominio;

/**
 * RN-11: el documento ya pertenece a un jugador activo en la liga. Es una regla que mira más
 * allá de un solo agregado, por eso vive en la capa de aplicación. El estado actual impide el
 * alta → HTTP 409.
 */
public class DocumentoYaActivoException extends ExcepcionDeDominio {

    public DocumentoYaActivoException(String documento) {
        super("documento-ya-activo", "El documento '%s' ya está activo en la liga".formatted(documento));
    }

    /** Respaldo de concurrencia: el índice parcial de Postgres atrapó la carrera que la
     *  consulta global de {@code RosterService} no alcanzó a ver. */
    public DocumentoYaActivoException() {
        super("documento-ya-activo", "El documento ya está activo en la liga");
    }
}
