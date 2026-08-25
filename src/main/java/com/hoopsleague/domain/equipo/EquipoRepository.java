package com.hoopsleague.domain.equipo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de persistencia del agregado {@link Equipo}. Es una interfaz del dominio: no
 * conoce JPA ni Spring, y la implementa un adaptador en {@code infrastructure.persistence}.
 * Se guarda y se carga el equipo entero, con su roster: una raíz, una transacción.
 */
public interface EquipoRepository {

    Equipo guardar(Equipo equipo);

    Optional<Equipo> buscarPorId(UUID id);

    List<Equipo> buscarTodos();

    boolean existePorNombre(String nombre);

    /**
     * RN-11: ¿hay algún jugador activo con ese documento en <b>toda la liga</b>? La consulta es
     * global e incluye el propio equipo destino; la decisión de qué equipos mirar es del
     * {@code RosterService}, no de este puerto.
     */
    boolean existeDocumentoActivo(String documento);
}
