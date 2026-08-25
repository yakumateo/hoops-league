package com.hoopsleague.application.tabla;

import com.hoopsleague.domain.equipo.Equipo;
import com.hoopsleague.domain.equipo.EquipoRepository;
import com.hoopsleague.domain.partido.Marcador;
import com.hoopsleague.domain.partido.Partido;
import com.hoopsleague.domain.partido.PartidoRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * HU-09 / RN-10: la tabla se calcula sobre los partidos finalizados. Victoria = 2, derrota = 1;
 * los equipos sin partidos aparecen en cero; el orden es puntos, luego diferencia, luego puntos
 * a favor.
 */
class TablaPosicionesQueryTest {

    private final EquipoRepository equipos = mock(EquipoRepository.class);
    private final PartidoRepository partidos = mock(PartidoRepository.class);
    private final TablaPosicionesQuery tabla = new TablaPosicionesQuery(equipos, partidos);

    private final LocalDate hoy = LocalDate.now();

    @Test
    void acumula_puntos_y_ordena_e_incluye_a_los_que_no_jugaron() {
        Equipo a = Equipo.crear("A", "Ciudad A");
        Equipo b = Equipo.crear("B", "Ciudad B");
        Equipo c = Equipo.crear("C", "Ciudad C");
        Equipo d = Equipo.crear("D", "Ciudad D"); // no juega: debe salir en cero
        when(equipos.buscarTodos()).thenReturn(List.of(a, b, c, d));
        when(partidos.buscarFinalizados()).thenReturn(List.of(
                finalizado(a, b, 100, 90),   // A gana
                finalizado(a, c, 80, 70),    // A gana
                finalizado(b, c, 95, 85)));  // B gana

        List<FilaTabla> filas = tabla.calcular();

        // Orden esperado por puntos: A(4), B(3), C(2), D(0)
        assertThat(filas).extracting(FilaTabla::nombre).containsExactly("A", "B", "C", "D");

        FilaTabla filaA = filas.get(0);
        assertThat(filaA.jugados()).isEqualTo(2);
        assertThat(filaA.ganados()).isEqualTo(2);
        assertThat(filaA.perdidos()).isZero();
        assertThat(filaA.puntos()).isEqualTo(4);           // 2 victorias × 2
        assertThat(filaA.diferencia()).isEqualTo(20);      // 180 - 160

        assertThat(filas.get(1).puntos()).isEqualTo(3);    // B: 1 victoria (2) + 1 derrota (1)
        assertThat(filas.get(2).puntos()).isEqualTo(2);    // C: 2 derrotas
        FilaTabla filaD = filas.get(3);
        assertThat(filaD.jugados()).isZero();
        assertThat(filaD.puntos()).isZero();
    }

    @Test
    void desempata_por_diferencia_de_puntos() {
        Equipo x = Equipo.crear("X", "Ciudad X");
        Equipo y = Equipo.crear("Y", "Ciudad Y");
        when(equipos.buscarTodos()).thenReturn(List.of(x, y));
        // Ambos quedan 1-1 (3 puntos), pero X tiene mejor diferencia
        when(partidos.buscarFinalizados()).thenReturn(List.of(
                finalizado(x, y, 50, 40),   // X +10
                finalizado(y, x, 45, 44))); // Y +1

        List<FilaTabla> filas = tabla.calcular();

        assertThat(filas).extracting(FilaTabla::puntos).containsExactly(3, 3);
        assertThat(filas).extracting(FilaTabla::nombre).containsExactly("X", "Y"); // X por diferencia
        assertThat(filas.get(0).diferencia()).isEqualTo(9);
        assertThat(filas.get(1).diferencia()).isEqualTo(-9);
    }

    private Partido finalizado(Equipo local, Equipo visitante, int puntosLocal, int puntosVisitante) {
        Partido partido = Partido.programar(local.id(), visitante.id(), hoy, hoy);
        partido.iniciar();
        partido.registrarResultado(new Marcador(puntosLocal, puntosVisitante));
        return partido;
    }
}
