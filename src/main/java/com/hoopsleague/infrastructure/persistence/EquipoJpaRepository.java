package com.hoopsleague.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Repositorio Spring Data del agregado equipo. Es un detalle de infraestructura: el puerto de
 * dominio {@code EquipoRepository} NO extiende esta interfaz; el adaptador la usa por dentro.
 */
interface EquipoJpaRepository extends JpaRepository<EquipoEntity, UUID> {

    boolean existsByNombre(String nombre);
}
