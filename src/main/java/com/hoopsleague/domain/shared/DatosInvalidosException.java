package com.hoopsleague.domain.shared;

/**
 * Datos que no cumplen una invariante de formato del dominio (campo en blanco,
 * valor fuera de rango). Se traduce a HTTP 400.
 */
public class DatosInvalidosException extends ExcepcionDeDominio {

    public DatosInvalidosException(String mensaje) {
        super("datos-invalidos", mensaje);
    }
}
