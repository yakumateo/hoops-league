package com.hoopsleague.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Consulta de solo lectura sobre jugadores para respaldar RN-11 (documento único entre activos
 * de toda la liga). Los jugadores se escriben en cascada desde el equipo; esta interfaz existe
 * únicamente para la consulta global de documentos.
 */
interface JugadorJpaRepository extends JpaRepository<JugadorEntity, UUID> {

    boolean existsByDocumentoAndActivoTrue(String documento);
}
