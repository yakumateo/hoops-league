package com.hoopsleague.application.partido;

import com.hoopsleague.application.shared.ConflictoDeAgendaException;
import com.hoopsleague.application.shared.EquipoNoEncontradoException;
import com.hoopsleague.application.shared.PartidoNoEncontradoException;
import com.hoopsleague.application.shared.RosterInsuficienteException;
import com.hoopsleague.domain.equipo.Equipo;
import com.hoopsleague.domain.equipo.EquipoRepository;
import com.hoopsleague.domain.partido.Marcador;
import com.hoopsleague.domain.partido.Partido;
import com.hoopsleague.domain.partido.PartidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Casos de uso sobre partidos. Hace cumplir las reglas que exigen mirar más allá del agregado
 * {@link Partido}: RN-05 (ambos equipos con al menos 5 activos) y RN-02 (conflicto de agenda).
 * Las reglas propias del partido —RN-01, RN-06 y la máquina de estados— las hace el agregado.
 */
@Service
@Transactional
public class PartidoService {

    private static final int MIN_ACTIVOS_PARA_JUGAR = 5;

    private final PartidoRepository partidos;
    private final EquipoRepository equipos;

    public PartidoService(PartidoRepository partidos, EquipoRepository equipos) {
        this.partidos = partidos;
        this.equipos = equipos;
    }

    public Partido programar(UUID equipoLocalId, UUID equipoVisitanteId, LocalDate fecha) {
        Equipo local = cargarEquipo(equipoLocalId);
        Equipo visitante = cargarEquipo(equipoVisitanteId);

        // RN-01 y RN-06 las verifica el agregado; se hace primero para que la identidad de equipos
        // y la fecha manden sobre las reglas de coordinación.
        Partido partido = Partido.programar(equipoLocalId, equipoVisitanteId, fecha, LocalDate.now());

        exigirRosterSuficiente(local);          // RN-05
        exigirRosterSuficiente(visitante);      // RN-05
        exigirAgendaLibre(equipoLocalId, fecha);        // RN-02
        exigirAgendaLibre(equipoVisitanteId, fecha);    // RN-02

        return partidos.guardar(partido);
    }

    @Transactional(readOnly = true)
    public List<Partido> listarPartidos() {
        return partidos.buscarTodos();
    }

    public Partido iniciar(UUID partidoId) {
        Partido partido = cargarPartido(partidoId);
        partido.iniciar();
        return partidos.guardar(partido);
    }

    public Partido registrarResultado(UUID partidoId, int puntosLocal, int puntosVisitante) {
        Partido partido = cargarPartido(partidoId);
        partido.registrarResultado(new Marcador(puntosLocal, puntosVisitante));
        return partidos.guardar(partido);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void exigirRosterSuficiente(Equipo equipo) {
        int activos = equipo.cantidadDeActivos();
        if (activos < MIN_ACTIVOS_PARA_JUGAR) {
            throw new RosterInsuficienteException(equipo.id(), activos, MIN_ACTIVOS_PARA_JUGAR);
        }
    }

    private void exigirAgendaLibre(UUID equipoId, LocalDate fecha) {
        if (partidos.existePartidoParaEquipoEnFecha(equipoId, fecha)) {
            throw new ConflictoDeAgendaException(equipoId, fecha);
        }
    }

    private Equipo cargarEquipo(UUID equipoId) {
        return equipos.buscarPorId(equipoId)
                .orElseThrow(() -> new EquipoNoEncontradoException(equipoId));
    }

    private Partido cargarPartido(UUID partidoId) {
        return partidos.buscarPorId(partidoId)
                .orElseThrow(() -> new PartidoNoEncontradoException(partidoId));
    }
}
