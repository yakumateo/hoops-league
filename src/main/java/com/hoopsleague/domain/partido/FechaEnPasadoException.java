package com.hoopsleague.domain.partido;

import com.hoopsleague.domain.shared.ExcepcionDeDominio;

import java.time.LocalDate;

/**
 * RN-06: no se programa un partido en una fecha pasada (el presente sí se acepta).
 * Datos válidos que violan una regla de negocio → HTTP 422.
 */
public class FechaEnPasadoException extends ExcepcionDeDominio {

    public FechaEnPasadoException(LocalDate fecha) {
        super("fecha-en-el-pasado", "No se puede programar un partido en una fecha pasada: %s".formatted(fecha));
    }
}
