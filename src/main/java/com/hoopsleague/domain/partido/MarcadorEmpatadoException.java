package com.hoopsleague.domain.partido;

import com.hoopsleague.domain.shared.ExcepcionDeDominio;

/**
 * RN-07: un partido finalizado no admite empate (en básquet el empate obliga a tiempo
 * extra). Datos válidos que violan una regla de negocio → HTTP 422.
 */
public class MarcadorEmpatadoException extends ExcepcionDeDominio {

    public MarcadorEmpatadoException(int puntos) {
        super("marcador-empatado", "El marcador final no puede estar empatado (%d-%d)".formatted(puntos, puntos));
    }
}
