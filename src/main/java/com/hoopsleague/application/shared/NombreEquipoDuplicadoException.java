package com.hoopsleague.application.shared;

import com.hoopsleague.domain.shared.ExcepcionDeDominio;

/** Ya existe un equipo con ese nombre. El estado de la liga impide el alta → HTTP 409. */
public class NombreEquipoDuplicadoException extends ExcepcionDeDominio {

    public NombreEquipoDuplicadoException(String nombre) {
        super("nombre-equipo-duplicado", "Ya existe un equipo llamado '%s'".formatted(nombre));
    }
}
