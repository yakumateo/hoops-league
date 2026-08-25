package com.hoopsleague.application.roster;

import com.hoopsleague.application.shared.DocumentoYaActivoException;
import com.hoopsleague.application.shared.EquipoNoEncontradoException;
import com.hoopsleague.application.shared.NombreEquipoDuplicadoException;
import com.hoopsleague.domain.equipo.Dorsal;
import com.hoopsleague.domain.equipo.Equipo;
import com.hoopsleague.domain.equipo.EquipoRepository;
import com.hoopsleague.domain.equipo.Jugador;
import com.hoopsleague.domain.equipo.JugadorNoEncontradoException;
import com.hoopsleague.domain.equipo.Posicion;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Casos de uso sobre equipos y sus rosters. Coordina el agregado {@link Equipo} con su puerto de
 * persistencia y hace cumplir las reglas que el agregado no puede ver por sí solo, porque miran
 * más allá de él: RN-11 (documento único en toda la liga).
 */
@Service
@Transactional
public class RosterService {

    private final EquipoRepository equipos;

    public RosterService(EquipoRepository equipos) {
        this.equipos = equipos;
    }

    // ── Equipos ──────────────────────────────────────────────────────────────

    public Equipo crearEquipo(String nombre, String ciudad) {
        if (nombre != null && equipos.existePorNombre(nombre.strip())) {
            throw new NombreEquipoDuplicadoException(nombre.strip());
        }
        return equipos.guardar(Equipo.crear(nombre, ciudad));
    }

    @Transactional(readOnly = true)
    public List<Equipo> listarEquipos() {
        return equipos.buscarTodos();
    }

    @Transactional(readOnly = true)
    public Equipo obtenerEquipo(UUID equipoId) {
        return cargar(equipoId);
    }

    // ── Roster ───────────────────────────────────────────────────────────────

    /**
     * HU-03 / RN-11: el documento no puede estar activo en <b>ningún</b> equipo de la liga, el
     * destino incluido. La consulta es global a propósito: si mirara solo los otros equipos, el
     * mismo documento entraría dos veces en este equipo con dorsales distintos y solo lo atraparía
     * el índice único como un 500 en lugar del 409 correcto.
     */
    public Jugador registrarJugador(UUID equipoId, String nombre, String apellido, String documento,
                                    int dorsal, Posicion posicion, Integer alturaCm) {
        Equipo equipo = cargar(equipoId);
        if (documento != null && equipos.existeDocumentoActivo(documento.strip())) {
            throw new DocumentoYaActivoException(documento.strip());
        }
        Jugador agregado = equipo.agregarJugador(nombre, apellido, documento, Dorsal.de(dorsal), posicion, alturaCm);
        Equipo guardado = equipos.guardar(equipo);
        return buscarJugador(guardado, agregado.id());
    }

    @Transactional(readOnly = true)
    public List<Jugador> listarJugadores(UUID equipoId, Posicion posicion, Boolean activo) {
        return cargar(equipoId).jugadores().stream()
                .filter(j -> activo == null || j.estaActivo() == activo)
                .filter(j -> posicion == null || j.posicion() == posicion)
                .toList();
    }

    @Transactional(readOnly = true)
    public Jugador obtenerJugador(UUID equipoId, UUID jugadorId) {
        return buscarJugador(cargar(equipoId), jugadorId);
    }

    public Jugador actualizarJugador(UUID equipoId, UUID jugadorId, String nombre, String apellido,
                                     Posicion posicion, Integer alturaCm, int dorsal) {
        Equipo equipo = cargar(equipoId);
        equipo.actualizarJugador(jugadorId, nombre, apellido, posicion, alturaCm, Dorsal.de(dorsal));
        return buscarJugador(equipos.guardar(equipo), jugadorId);
    }

    public void darDeBajaJugador(UUID equipoId, UUID jugadorId) {
        Equipo equipo = cargar(equipoId);
        equipo.darDeBaja(jugadorId);
        equipos.guardar(equipo);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Equipo cargar(UUID equipoId) {
        return equipos.buscarPorId(equipoId)
                .orElseThrow(() -> new EquipoNoEncontradoException(equipoId));
    }

    private Jugador buscarJugador(Equipo equipo, UUID jugadorId) {
        return equipo.jugadores().stream()
                .filter(j -> j.id().equals(jugadorId))
                .findFirst()
                .orElseThrow(() -> new JugadorNoEncontradoException(jugadorId));
    }
}
