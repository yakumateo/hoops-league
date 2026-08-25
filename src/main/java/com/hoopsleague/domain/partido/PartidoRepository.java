package com.hoopsleague.domain.partido;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de persistencia del agregado {@link Partido}. Interfaz del dominio, implementada por
 * un adaptador en {@code infrastructure.persistence}. El partido referencia a los equipos por
 * identificador, así que aquí no aparece {@code Equipo}: cada agregado se guarda por separado.
 */
public interface PartidoRepository {

    Partido guardar(Partido partido);

    Optional<Partido> buscarPorId(UUID id);

    List<Partido> buscarTodos();

    /** Solo los partidos FINALIZADO, insumo de la tabla de posiciones (RN-10). */
    List<Partido> buscarFinalizados();

    /**
     * RN-02: ¿el equipo ya tiene un partido esa fecha, como local o visitante? Los partidos
     * suspendidos no cuentan: liberan la fecha para reprogramar.
     */
    boolean existePartidoParaEquipoEnFecha(UUID equipoId, LocalDate fecha);
}
