package com.hoopsleague.domain.partido;

import com.hoopsleague.domain.shared.DatosInvalidosException;

/**
 * Marcador final de un partido. Value object: modela el resultado <b>final</b>, no el
 * marcador en curso. Por eso hace cumplir en construcción tanto RN-12 (puntos no
 * negativos) como RN-07 (no admite empate): un marcador que existe es siempre un
 * resultado válido de un partido terminado.
 *
 * <p>Si el alcance incluyera marcador en vivo (p. ej. 20-20 en el segundo cuarto),
 * RN-07 dejaría de ser una invariante del valor y pasaría a ser una regla de la
 * transición a {@code FINALIZADO}.
 */
public record Marcador(int puntosLocal, int puntosVisitante) {

    public Marcador {
        if (puntosLocal < 0 || puntosVisitante < 0) {                 // RN-12
            throw new DatosInvalidosException(
                    "Los puntos no pueden ser negativos (%d-%d)".formatted(puntosLocal, puntosVisitante));
        }
        if (puntosLocal == puntosVisitante) {                          // RN-07
            throw new MarcadorEmpatadoException(puntosLocal);
        }
    }

    public boolean ganoLocal() {
        return puntosLocal > puntosVisitante;
    }
}
