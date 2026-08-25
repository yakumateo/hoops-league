package com.hoopsleague.domain.partido;

import com.hoopsleague.domain.shared.DatosInvalidosException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PartidoTest {

    private static final UUID LOCAL = UUID.randomUUID();
    private static final UUID VISITANTE = UUID.randomUUID();
    private static final LocalDate HOY = LocalDate.of(2026, 1, 15);

    private Partido programado() {
        return Partido.programar(LOCAL, VISITANTE, HOY.plusDays(7), HOY);
    }

    private Partido enCurso() {
        Partido partido = programado();
        partido.iniciar();
        return partido;
    }

    private Partido finalizado() {
        Partido partido = enCurso();
        partido.registrarResultado(new Marcador(80, 75));
        return partido;
    }

    private Partido suspendido() {
        Partido partido = programado();
        partido.suspender("Cancha inundada");
        return partido;
    }

    // ── HU-07: programar ─────────────────────────────────────────────────────

    @Test
    void programar_con_equipos_distintos_y_fecha_futura_queda_programado() {
        Partido partido = Partido.programar(LOCAL, VISITANTE, HOY.plusDays(3), HOY);

        assertEquals(EstadoPartido.PROGRAMADO, partido.estado());
    }

    @Test
    void programar_con_fecha_de_hoy_se_acepta() {
        assertDoesNotThrow(() -> Partido.programar(LOCAL, VISITANTE, HOY, HOY));
    }

    @Test
    void programar_con_el_mismo_equipo_en_ambos_lados_es_rechazado() {
        assertThrows(EquiposIdenticosException.class,
                () -> Partido.programar(LOCAL, LOCAL, HOY.plusDays(3), HOY));
    }

    @Test
    void programar_con_fecha_anterior_a_hoy_es_rechazado() {
        assertThrows(FechaEnPasadoException.class,
                () -> Partido.programar(LOCAL, VISITANTE, HOY.minusDays(1), HOY));
    }

    // ── Transiciones permitidas ──────────────────────────────────────────────

    @Test
    void iniciar_pasa_de_programado_a_en_curso() {
        Partido partido = programado();
        partido.iniciar();

        assertEquals(EstadoPartido.EN_CURSO, partido.estado());
    }

    @Test
    void registrar_resultado_desde_en_curso_finaliza_con_marcador() {
        Partido partido = enCurso();
        partido.registrarResultado(new Marcador(80, 75));

        assertEquals(EstadoPartido.FINALIZADO, partido.estado());
        assertTrue(partido.marcador().isPresent());
    }

    @Test
    void suspender_desde_programado_pasa_a_suspendido() {
        Partido partido = programado();
        partido.suspender("Cancha inundada");

        assertEquals(EstadoPartido.SUSPENDIDO, partido.estado());
        assertEquals("Cancha inundada", partido.motivoSuspension().orElseThrow());
    }

    @Test
    void suspender_con_motivo_vacio_es_rechazado() {
        Partido partido = programado();

        assertThrows(DatosInvalidosException.class, () -> partido.suspender("   "));
    }

    // ── Transiciones no permitidas (RN-08) ───────────────────────────────────

    @Test
    void registrar_resultado_desde_programado_es_transicion_no_permitida() {
        Partido partido = programado();

        assertThrows(TransicionNoPermitidaException.class,
                () -> partido.registrarResultado(new Marcador(80, 75)));
    }

    @Test
    void desde_finalizado_no_hay_transicion_valida() {
        Partido partido = finalizado();

        assertThrows(TransicionNoPermitidaException.class, partido::iniciar);
        assertThrows(TransicionNoPermitidaException.class,
                () -> partido.registrarResultado(new Marcador(90, 80)));
        assertThrows(TransicionNoPermitidaException.class, () -> partido.suspender("motivo"));
    }

    @Test
    void desde_suspendido_no_hay_transicion_valida() {
        Partido partido = suspendido();

        assertThrows(TransicionNoPermitidaException.class, partido::iniciar);
        assertThrows(TransicionNoPermitidaException.class,
                () -> partido.registrarResultado(new Marcador(90, 80)));
    }

    @Test
    void no_se_puede_suspender_un_partido_en_curso() {
        Partido partido = enCurso();

        assertThrows(TransicionNoPermitidaException.class, () -> partido.suspender("motivo"));
    }
}
