package com.hoopsleague.infrastructure.persistence;

import com.hoopsleague.domain.partido.EstadoPartido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Repositorio Spring Data del agregado partido. Detalle de infraestructura tras el puerto. */
interface PartidoJpaRepository extends JpaRepository<PartidoEntity, UUID> {

    List<PartidoEntity> findByEstado(EstadoPartido estado);

    /**
     * RN-02: ¿el equipo ya juega esa fecha (como local o visitante)? Un partido suspendido no
     * bloquea la fecha, así que se excluye.
     */
    @Query("""
            SELECT COUNT(p) > 0 FROM PartidoEntity p
            WHERE (p.equipoLocalId = :equipoId OR p.equipoVisitanteId = :equipoId)
              AND p.fecha = :fecha
              AND p.estado <> com.hoopsleague.domain.partido.EstadoPartido.SUSPENDIDO
            """)
    boolean existePartidoParaEquipoEnFecha(@Param("equipoId") UUID equipoId, @Param("fecha") LocalDate fecha);
}
