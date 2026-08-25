package com.hoopsleague.domain.equipo;

import com.hoopsleague.domain.shared.DatosInvalidosException;

/**
 * Número de camiseta. Value object: su validez de rango (RN-03) se garantiza en
 * la construcción, así que un {@code Dorsal} que existe está siempre entre 0 y 99.
 * La unicidad entre jugadores activos es responsabilidad del agregado {@link Equipo}.
 */
public record Dorsal(int numero) {

    private static final int MINIMO = 0;
    private static final int MAXIMO = 99;

    public Dorsal {
        if (numero < MINIMO || numero > MAXIMO) {
            throw new DatosInvalidosException(
                    "El dorsal debe estar entre %d y %d, fue %d".formatted(MINIMO, MAXIMO, numero));
        }
    }

    public static Dorsal de(int numero) {
        return new Dorsal(numero);
    }

    @Override
    public String toString() {
        return Integer.toString(numero);
    }
}
