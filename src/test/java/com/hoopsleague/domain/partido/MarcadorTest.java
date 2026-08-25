package com.hoopsleague.domain.partido;

import com.hoopsleague.domain.shared.DatosInvalidosException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MarcadorTest {

    // HU-08: marcador empatado → marcador-empatado (RN-07). El VO lo impide en construcción,
    // así que un empate no puede siquiera llegar a registrarResultado().
    @Test
    void rechaza_un_marcador_empatado() {
        assertThrows(MarcadorEmpatadoException.class, () -> new Marcador(20, 20));
    }

    // HU-08: algún puntaje negativo → datos-invalidos (RN-12).
    @Test
    void rechaza_puntaje_local_negativo() {
        assertThrows(DatosInvalidosException.class, () -> new Marcador(-1, 10));
    }

    @Test
    void rechaza_puntaje_visitante_negativo() {
        assertThrows(DatosInvalidosException.class, () -> new Marcador(10, -1));
    }

    @Test
    void acepta_un_marcador_no_empatado_y_no_negativo() {
        assertDoesNotThrow(() -> new Marcador(80, 75));
    }
}
