package com.hoopsleague.application.tabla;

import com.hoopsleague.domain.equipo.Equipo;
import com.hoopsleague.domain.equipo.EquipoRepository;
import com.hoopsleague.domain.partido.Marcador;
import com.hoopsleague.domain.partido.Partido;
import com.hoopsleague.domain.partido.PartidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * RN-10: calcula la tabla de posiciones en Java, acumulando sobre los partidos FINALIZADO.
 * A esta escala (decenas de partidos) el cálculo es instantáneo y el criterio de desempate
 * queda explícito y a la vista; con miles de partidos se movería a una proyección.
 *
 * <p>Victoria = 2 puntos, derrota = 1, y los no finalizados no puntúan (ya vienen filtrados).
 * Todos los equipos aparecen, incluso los que no han jugado, con todo en cero.
 */
@Service
public class TablaPosicionesQuery {

    private final EquipoRepository equipos;
    private final PartidoRepository partidos;

    public TablaPosicionesQuery(EquipoRepository equipos, PartidoRepository partidos) {
        this.equipos = equipos;
        this.partidos = partidos;
    }

    @Transactional(readOnly = true)
    public List<FilaTabla> calcular() {
        Map<UUID, Acumulador> tabla = new LinkedHashMap<>();
        for (Equipo equipo : equipos.buscarTodos()) {
            tabla.put(equipo.id(), new Acumulador(equipo.id(), equipo.nombre()));
        }

        for (Partido partido : partidos.buscarFinalizados()) {
            Marcador marcador = partido.marcador().orElseThrow(); // un FINALIZADO siempre tiene marcador
            Acumulador local = tabla.get(partido.equipoLocalId());
            Acumulador visitante = tabla.get(partido.equipoVisitanteId());
            if (local != null) {
                local.registrar(marcador.puntosLocal(), marcador.puntosVisitante());
            }
            if (visitante != null) {
                visitante.registrar(marcador.puntosVisitante(), marcador.puntosLocal());
            }
        }

        return tabla.values().stream()
                .map(Acumulador::aFila)
                .sorted(Comparator
                        .comparingInt(FilaTabla::puntos).reversed()
                        .thenComparing(Comparator.comparingInt(FilaTabla::diferencia).reversed())
                        .thenComparing(Comparator.comparingInt(FilaTabla::puntosFavor).reversed()))
                .toList();
    }

    /** Acumulador mutable de una fila mientras se recorren los partidos. */
    private static final class Acumulador {
        private final UUID equipoId;
        private final String nombre;
        private int jugados;
        private int ganados;
        private int perdidos;
        private int puntosFavor;
        private int puntosContra;

        private Acumulador(UUID equipoId, String nombre) {
            this.equipoId = equipoId;
            this.nombre = nombre;
        }

        private void registrar(int propios, int ajenos) {
            jugados++;
            puntosFavor += propios;
            puntosContra += ajenos;
            if (propios > ajenos) {
                ganados++;
            } else {
                perdidos++; // no hay empates: un FINALIZADO nunca queda igualado (RN-07)
            }
        }

        private FilaTabla aFila() {
            int puntos = ganados * 2 + perdidos; // RN-10: victoria 2, derrota 1
            return new FilaTabla(equipoId, nombre, jugados, ganados, perdidos,
                    puntosFavor, puntosContra, puntosFavor - puntosContra, puntos);
        }
    }
}
