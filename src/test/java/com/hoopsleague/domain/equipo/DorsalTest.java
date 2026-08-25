package com.hoopsleague.domain.equipo;

import com.hoopsleague.domain.shared.DatosInvalidosException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** RN-03 (rango): el dorsal solo existe si está entre 0 y 99. */
class DorsalTest {

    @ParameterizedTest
    @ValueSource(ints = {-1, 100, 999})
    void rechaza_un_dorsal_fuera_de_rango(int numero) {
        assertThrows(DatosInvalidosException.class, () -> Dorsal.de(numero));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 23, 99})
    void acepta_un_dorsal_dentro_de_rango(int numero) {
        assertDoesNotThrow(() -> Dorsal.de(numero));
    }
}
