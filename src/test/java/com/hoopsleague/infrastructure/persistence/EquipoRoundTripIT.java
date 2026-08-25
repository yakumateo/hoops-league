package com.hoopsleague.infrastructure.persistence;

import com.hoopsleague.domain.equipo.Dorsal;
import com.hoopsleague.domain.equipo.Equipo;
import com.hoopsleague.domain.equipo.EquipoRepository;
import com.hoopsleague.domain.equipo.Jugador;
import com.hoopsleague.domain.equipo.Posicion;
import com.hoopsleague.infrastructure.IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Fase 4a: un {@link Equipo} con roster <b>mixto</b> (activos + una baja) debe volver idéntico
 * de la base. Si el mapper filtrara por activos en la ida o en la vuelta, perdería historial en
 * silencio y ningún test unitario lo detectaría. También cubre la altura nula (campo opcional).
 */
class EquipoRoundTripIT extends IntegrationTestBase {

    @Autowired
    private EquipoRepository equipos;

    @Test
    void un_equipo_con_roster_mixto_vuelve_identico_de_la_base() {
        Equipo equipo = Equipo.crear("Warriors", "San Francisco");
        equipo.agregarJugador("Stephen", "Curry", "DOC-30", Dorsal.de(30), Posicion.BASE, 188);
        equipo.agregarJugador("Klay", "Thompson", "DOC-11", Dorsal.de(11), Posicion.ESCOLTA, 198);
        Jugador baja = equipo.agregarJugador("Draymond", "Green", "DOC-23", Dorsal.de(23), Posicion.ALA_PIVOT, null);
        equipo.darDeBaja(baja.id());

        equipos.guardar(equipo);

        Equipo recargado = equipos.buscarPorId(equipo.id()).orElseThrow();
        assertThat(recargado.nombre()).isEqualTo("Warriors");
        assertThat(recargado.ciudad()).isEqualTo("San Francisco");
        assertThat(recargado.jugadores()).hasSize(3);   // los dos activos y la baja
        assertThat(recargado.cantidadDeActivos()).isEqualTo(2);

        Jugador curry = buscar(recargado, "DOC-30");
        assertThat(curry.apellido()).isEqualTo("Curry");
        assertThat(curry.dorsal()).isEqualTo(Dorsal.de(30));
        assertThat(curry.alturaCm()).isEqualTo(188);
        assertThat(curry.estaActivo()).isTrue();

        Jugador green = buscar(recargado, "DOC-23");
        assertThat(green.estaActivo()).isFalse();        // la baja se preservó
        assertThat(green.alturaCm()).isNull();           // altura opcional, ida y vuelta
    }

    private Jugador buscar(Equipo equipo, String documento) {
        return equipo.jugadores().stream()
                .filter(j -> j.documento().equals(documento))
                .findFirst()
                .orElseThrow();
    }

    // Guarda de sanidad para que quede claro que el id no se altera en la persistencia.
    @Test
    void conserva_el_identificador_generado_en_la_creacion() {
        Equipo equipo = Equipo.crear("Bulls", "Chicago");
        UUID idOriginal = equipo.id();

        equipos.guardar(equipo);

        Optional<Equipo> recargado = equipos.buscarPorId(idOriginal);
        assertThat(recargado).isPresent();
        assertThat(recargado.get().id()).isEqualTo(idOriginal);
    }
}
