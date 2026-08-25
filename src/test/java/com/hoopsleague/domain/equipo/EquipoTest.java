package com.hoopsleague.domain.equipo;

import com.hoopsleague.domain.shared.DatosInvalidosException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EquipoTest {

    private Equipo nuevoEquipo() {
        return Equipo.crear("Lakers", "Los Angeles");
    }

    private Jugador agregar(Equipo equipo, int dorsal) {
        return equipo.agregarJugador(
                "Jugador " + dorsal, "Apellido " + dorsal, "DOC-" + dorsal, Dorsal.de(dorsal), Posicion.BASE, 190);
    }

    @Test
    void agrega_un_jugador_y_lo_deja_activo() {
        Equipo equipo = nuevoEquipo();

        Jugador jugador = agregar(equipo, 23);

        assertEquals(1, equipo.cantidadDeActivos());
        assertEquals(Dorsal.de(23), jugador.dorsal());
    }

    // ── RN-03: dorsal único entre jugadores activos ──────────────────────────

    @Test
    void rechaza_un_dorsal_ya_usado_por_un_jugador_activo() {
        Equipo equipo = nuevoEquipo();
        agregar(equipo, 23);

        assertThrows(DorsalOcupadoException.class, () -> agregar(equipo, 23));
    }

    // ── RN-04: máximo 12 jugadores activos ───────────────────────────────────

    @Test
    void rechaza_al_jugador_numero_trece() {
        Equipo equipo = nuevoEquipo();
        for (int dorsal = 1; dorsal <= Equipo.MAX_JUGADORES_ACTIVOS; dorsal++) {
            agregar(equipo, dorsal);
        }

        assertThrows(RosterCompletoException.class, () -> agregar(equipo, 50));
    }

    // ── RN-09: la baja libera el dorsal ──────────────────────────────────────

    @Test
    void tras_la_baja_el_dorsal_vuelve_a_estar_disponible() {
        Equipo equipo = nuevoEquipo();
        Jugador titular = agregar(equipo, 23);

        equipo.darDeBaja(titular.id());

        assertEquals(0, equipo.cantidadDeActivos());
        assertDoesNotThrow(() -> agregar(equipo, 23));
        assertEquals(1, equipo.cantidadDeActivos());
    }

    @Test
    void la_baja_no_cuenta_para_el_maximo_de_activos() {
        Equipo equipo = nuevoEquipo();
        Jugador titular = agregar(equipo, 1);
        for (int dorsal = 2; dorsal <= Equipo.MAX_JUGADORES_ACTIVOS; dorsal++) {
            agregar(equipo, dorsal);
        }
        equipo.darDeBaja(titular.id()); // queda 11 activos

        assertDoesNotThrow(() -> agregar(equipo, 99)); // el nº 12 vuelve a caber
    }

    @Test
    void dar_de_baja_dos_veces_es_idempotente_y_no_falla() {
        Equipo equipo = nuevoEquipo();
        Jugador titular = agregar(equipo, 23);
        equipo.darDeBaja(titular.id());

        // segunda baja sobre un jugador que existe pero ya está inactivo: no-op, sin excepción
        assertDoesNotThrow(() -> equipo.darDeBaja(titular.id()));
        assertEquals(0, equipo.cantidadDeActivos());
    }

    @Test
    void rechaza_dar_de_baja_a_un_jugador_inexistente() {
        Equipo equipo = nuevoEquipo();

        assertThrows(JugadorNoEncontradoException.class, () -> equipo.darDeBaja(UUID.randomUUID()));
    }

    // ── HU-05: actualización de jugador (reasignación de dorsal desde la raíz) ─

    @Test
    void rechaza_actualizar_a_un_dorsal_ocupado_por_otro_activo() {
        Equipo equipo = nuevoEquipo();
        agregar(equipo, 10);
        Jugador otro = agregar(equipo, 23);

        assertThrows(DorsalOcupadoException.class, () ->
                equipo.actualizarJugador(otro.id(), "Nuevo", "Nombre", Posicion.ALERO, 200, Dorsal.de(10)));
    }

    @Test
    void aceptar_asignar_el_mismo_dorsal_que_ya_tenia() {
        Equipo equipo = nuevoEquipo();
        Jugador jugador = agregar(equipo, 23);

        // no colisiona consigo mismo
        assertDoesNotThrow(() ->
                equipo.actualizarJugador(jugador.id(), "Nuevo", "Nombre", Posicion.PIVOT, 205, Dorsal.de(23)));
        assertEquals(Dorsal.de(23), jugador.dorsal());
        assertEquals("Nuevo", jugador.nombre());
    }

    // ── Invariantes de formato de los campos nuevos ──────────────────────────

    @Test
    void rechaza_crear_un_equipo_sin_ciudad() {
        assertThrows(DatosInvalidosException.class, () -> Equipo.crear("Bulls", "  "));
    }

    @Test
    void rechaza_una_altura_fuera_de_rango() {
        Equipo equipo = nuevoEquipo();

        assertThrows(DatosInvalidosException.class, () ->
                equipo.agregarJugador("Alto", "Mucho", "DOC-X", Dorsal.de(7), Posicion.PIVOT, 300));
    }
}
