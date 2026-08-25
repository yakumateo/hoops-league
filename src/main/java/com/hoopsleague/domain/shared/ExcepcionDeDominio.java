package com.hoopsleague.domain.shared;

/**
 * Raíz de las excepciones de dominio. Cada una lleva un {@code codigo} estable
 * que la capa REST traduce a una respuesta problem+json (RFC 7807). El dominio
 * no conoce códigos HTTP: solo nombra la violación.
 */
public abstract class ExcepcionDeDominio extends RuntimeException {

    private final String codigo;

    protected ExcepcionDeDominio(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }

    public String codigo() {
        return codigo;
    }
}
