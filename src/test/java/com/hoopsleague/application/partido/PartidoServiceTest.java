package com.hoopsleague.application.partido;

import com.hoopsleague.application.shared.ConflictoDeAgendaException;
import com.hoopsleague.application.shared.EquipoNoEncontradoException;
import com.hoopsleague.application.shared.PartidoNoEncontradoException;
import com.hoopsleague.application.shared.RosterInsuficienteException;
import com.hoopsleague.domain.equipo.Dorsal;
import com.hoopsleague.domain.equipo.Equipo;
import com.hoopsleague.domain.equipo.EquipoRepository;
import com.hoopsleague.domain.equipo.Posicion;
import com.hoopsleague.domain.partido.EstadoPartido;
import com.hoopsleague.domain.partido.MarcadorEmpatadoException;
import com.hoopsleague.domain.partido.Partido;
import com.hoopsleague.domain.partido.PartidoRepository;
import com.hoopsleague.domain.partido.EquiposIdenticosException;
import com.hoopsleague.domain.partido.FechaEnPasadoException;
import com.hoopsleague.domain.partido.TransicionNoPermitidaException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Casos de uso de partidos con repositorios mockeados. Cubre las reglas que el servicio hace
 * cumplir por coordinar más de un agregado (RN-02, RN-05) y verifica el ordenamiento de las
 * verificaciones frente a las reglas propias del agregado (RN-01, RN-06). HU-07 y HU-08.
 */
class PartidoServiceTest {

    private final PartidoRepository partidos = mock(PartidoRepository.class);
    private final EquipoRepository equipos = mock(EquipoRepository.class);
    private final PartidoService service = new PartidoService(partidos, equipos);

    private final LocalDate manana = LocalDate.now().plusDays(1);

    // ── HU-07: programar ─────────────────────────────────────────────────────

    @Test
    void programa_un_partido_con_dos_equipos_validos_y_fecha_futura() {
        Equipo local = equipoCon(5);
        Equipo visitante = equipoCon(5);
        stubEquipos(local, visitante);
        when(partidos.existePartidoParaEquipoEnFecha(any(), eq(manana))).thenReturn(false);
        when(partidos.guardar(any())).thenAnswer(i -> i.getArgument(0));

        Partido partido = service.programar(local.id(), visitante.id(), manana);

        assertThat(partido.estado()).isEqualTo(EstadoPartido.PROGRAMADO);
    }

    @Test
    void rechaza_el_mismo_equipo_en_ambos_lados() {
        Equipo equipo = equipoCon(5);
        when(equipos.buscarPorId(equipo.id())).thenReturn(Optional.of(equipo));

        assertThatThrownBy(() -> service.programar(equipo.id(), equipo.id(), manana))
                .isInstanceOf(EquiposIdenticosException.class);
    }

    @Test
    void rechaza_cuando_un_equipo_no_llega_a_cinco_activos() {
        Equipo local = equipoCon(4);
        Equipo visitante = equipoCon(5);
        stubEquipos(local, visitante);

        assertThatThrownBy(() -> service.programar(local.id(), visitante.id(), manana))
                .isInstanceOf(RosterInsuficienteException.class);
    }

    @Test
    void rechaza_cuando_un_equipo_ya_tiene_un_partido_esa_fecha() {
        Equipo local = equipoCon(5);
        Equipo visitante = equipoCon(5);
        stubEquipos(local, visitante);
        when(partidos.existePartidoParaEquipoEnFecha(local.id(), manana)).thenReturn(true);

        assertThatThrownBy(() -> service.programar(local.id(), visitante.id(), manana))
                .isInstanceOf(ConflictoDeAgendaException.class);
    }

    @Test
    void rechaza_una_fecha_en_el_pasado() {
        Equipo local = equipoCon(5);
        Equipo visitante = equipoCon(5);
        stubEquipos(local, visitante);

        assertThatThrownBy(() -> service.programar(local.id(), visitante.id(), LocalDate.now().minusDays(1)))
                .isInstanceOf(FechaEnPasadoException.class);
    }

    @Test
    void rechaza_un_equipo_inexistente() {
        UUID inexistente = UUID.randomUUID();
        when(equipos.buscarPorId(inexistente)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.programar(inexistente, UUID.randomUUID(), manana))
                .isInstanceOf(EquipoNoEncontradoException.class);
    }

    // ── HU-08: iniciar y registrar resultado ─────────────────────────────────

    @Test
    void inicia_un_partido_programado() {
        Partido programado = Partido.programar(UUID.randomUUID(), UUID.randomUUID(), manana, LocalDate.now());
        when(partidos.buscarPorId(programado.id())).thenReturn(Optional.of(programado));
        when(partidos.guardar(any())).thenAnswer(i -> i.getArgument(0));

        Partido resultado = service.iniciar(programado.id());

        assertThat(resultado.estado()).isEqualTo(EstadoPartido.EN_CURSO);
    }

    @Test
    void registra_el_resultado_de_un_partido_en_curso() {
        Partido enCurso = enCurso();
        when(partidos.buscarPorId(enCurso.id())).thenReturn(Optional.of(enCurso));
        when(partidos.guardar(any())).thenAnswer(i -> i.getArgument(0));

        Partido resultado = service.registrarResultado(enCurso.id(), 100, 98);

        assertThat(resultado.estado()).isEqualTo(EstadoPartido.FINALIZADO);
        assertThat(resultado.marcador()).isPresent();
    }

    @Test
    void rechaza_un_marcador_empatado() {
        Partido enCurso = enCurso();
        when(partidos.buscarPorId(enCurso.id())).thenReturn(Optional.of(enCurso));

        assertThatThrownBy(() -> service.registrarResultado(enCurso.id(), 88, 88))
                .isInstanceOf(MarcadorEmpatadoException.class);
    }

    @Test
    void rechaza_registrar_resultado_sobre_un_partido_no_iniciado() {
        Partido programado = Partido.programar(UUID.randomUUID(), UUID.randomUUID(), manana, LocalDate.now());
        when(partidos.buscarPorId(programado.id())).thenReturn(Optional.of(programado));

        assertThatThrownBy(() -> service.registrarResultado(programado.id(), 100, 98))
                .isInstanceOf(TransicionNoPermitidaException.class);
    }

    @Test
    void rechaza_operar_sobre_un_partido_inexistente() {
        UUID inexistente = UUID.randomUUID();
        when(partidos.buscarPorId(inexistente)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.iniciar(inexistente))
                .isInstanceOf(PartidoNoEncontradoException.class);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void stubEquipos(Equipo local, Equipo visitante) {
        when(equipos.buscarPorId(local.id())).thenReturn(Optional.of(local));
        when(equipos.buscarPorId(visitante.id())).thenReturn(Optional.of(visitante));
    }

    private Partido enCurso() {
        Partido partido = Partido.programar(UUID.randomUUID(), UUID.randomUUID(), manana, LocalDate.now());
        partido.iniciar();
        return partido;
    }

    private Equipo equipoCon(int activos) {
        Equipo equipo = Equipo.crear("Equipo " + UUID.randomUUID(), "Ciudad");
        for (int dorsal = 1; dorsal <= activos; dorsal++) {
            equipo.agregarJugador("N" + dorsal, "A" + dorsal, "DOC-" + UUID.randomUUID(),
                    Dorsal.de(dorsal), Posicion.BASE, 190);
        }
        return equipo;
    }
}
