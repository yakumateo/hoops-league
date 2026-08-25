package com.hoopsleague.domain.partido;

import com.hoopsleague.domain.shared.ExcepcionDeDominio;

/**
 * RN-01: un equipo no puede jugar contra sí mismo. Datos sintácticamente válidos que
 * violan una regla de negocio → HTTP 422.
 */
public class EquiposIdenticosException extends ExcepcionDeDominio {

    public EquiposIdenticosException() {
        super("equipos-identicos", "Un equipo no puede jugar contra sí mismo");
    }
}
