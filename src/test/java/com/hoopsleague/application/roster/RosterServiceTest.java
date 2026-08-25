package com.hoopsleague.application.roster;

import com.hoopsleague.application.shared.DocumentoYaActivoException;
import com.hoopsleague.application.shared.EquipoNoEncontradoException;
import com.hoopsleague.application.shared.NombreEquipoDuplicadoException;
import com.hoopsleague.domain.equipo.Equipo;
import com.hoopsleague.domain.equipo.EquipoRepository;
import com.hoopsleague.domain.equipo.Jugador;
import com.hoopsleague.domain.equipo.Posicion;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Casos de uso de equipos y roster con repositorio mockeado. Se centra en RN-11 (documento único
 * en la liga, consulta global que incluye el propio equipo) y en el nombre de equipo duplicado.
 */
class RosterServiceTest {

    private final EquipoRepository equipos = mock(EquipoRepository.class);
    private final RosterService service = new RosterService(equipos);

    @Test
    void rechaza_registrar_un_equipo_con_nombre_ya_existente() {
        when(equipos.existePorNombre("Lakers")).thenReturn(true);

        assertThatThrownBy(() -> service.crearEquipo("Lakers", "Los Angeles"))
                .isInstanceOf(NombreEquipoDuplicadoException.class);
    }

    @Test
    void registra_un_equipo_nuevo() {
        when(equipos.existePorNombre(any())).thenReturn(false);
        when(equipos.guardar(any())).thenAnswer(i -> i.getArgument(0));

        Equipo equipo = service.crearEquipo("Bulls", "Chicago");

        assertThat(equipo.nombre()).isEqualTo("Bulls");
        assertThat(equipo.ciudad()).isEqualTo("Chicago");
    }

    // ── RN-11: la consulta de documento es global e incluye el propio equipo ─

    @Test
    void rechaza_un_documento_ya_activo_en_la_liga() {
        Equipo equipo = Equipo.crear("Nets", "Brooklyn");
        when(equipos.buscarPorId(equipo.id())).thenReturn(Optional.of(equipo));
        when(equipos.existeDocumentoActivo("DOC-1")).thenReturn(true);

        assertThatThrownBy(() ->
                service.registrarJugador(equipo.id(), "Kevin", "Durant", "DOC-1", 7, Posicion.ALERO, 208))
                .isInstanceOf(DocumentoYaActivoException.class);
    }

    @Test
    void registra_un_jugador_cuando_el_documento_esta_libre() {
        Equipo equipo = Equipo.crear("Suns", "Phoenix");
        when(equipos.buscarPorId(equipo.id())).thenReturn(Optional.of(equipo));
        when(equipos.existeDocumentoActivo("DOC-2")).thenReturn(false);
        when(equipos.guardar(any())).thenAnswer(i -> i.getArgument(0));

        Jugador jugador = service.registrarJugador(equipo.id(), "Devin", "Booker", "DOC-2", 1, Posicion.ESCOLTA, 198);

        assertThat(jugador.apellido()).isEqualTo("Booker");
        assertThat(jugador.estaActivo()).isTrue();
    }

    @Test
    void rechaza_registrar_jugador_en_un_equipo_inexistente() {
        UUID inexistente = UUID.randomUUID();
        when(equipos.buscarPorId(inexistente)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                service.registrarJugador(inexistente, "X", "Y", "DOC-3", 5, Posicion.BASE, 190))
                .isInstanceOf(EquipoNoEncontradoException.class);
    }
}
