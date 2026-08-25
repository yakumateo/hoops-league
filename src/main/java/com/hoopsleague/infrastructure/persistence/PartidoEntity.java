package com.hoopsleague.infrastructure.persistence;

import com.hoopsleague.domain.partido.EstadoPartido;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Entidad JPA de un partido. Referencia a los equipos por identificador, igual que el agregado
 * de dominio: no hay relación JPA hacia {@code EquipoEntity}, cada agregado se guarda aparte.
 */
@Entity
@Table(name = "partidos")
class PartidoEntity {

    @Id
    private UUID id;

    @Column(name = "equipo_local_id", nullable = false)
    private UUID equipoLocalId;

    @Column(name = "equipo_visitante_id", nullable = false)
    private UUID equipoVisitanteId;

    @Column(nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPartido estado;

    @Column(name = "puntos_local")
    private Integer puntosLocal;

    @Column(name = "puntos_visitante")
    private Integer puntosVisitante;

    @Column(name = "motivo_suspension", length = 255)
    private String motivoSuspension;

    protected PartidoEntity() {
        // requerido por JPA
    }

    UUID getId() {
        return id;
    }

    void setId(UUID id) {
        this.id = id;
    }

    UUID getEquipoLocalId() {
        return equipoLocalId;
    }

    void setEquipoLocalId(UUID equipoLocalId) {
        this.equipoLocalId = equipoLocalId;
    }

    UUID getEquipoVisitanteId() {
        return equipoVisitanteId;
    }

    void setEquipoVisitanteId(UUID equipoVisitanteId) {
        this.equipoVisitanteId = equipoVisitanteId;
    }

    LocalDate getFecha() {
        return fecha;
    }

    void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    EstadoPartido getEstado() {
        return estado;
    }

    void setEstado(EstadoPartido estado) {
        this.estado = estado;
    }

    Integer getPuntosLocal() {
        return puntosLocal;
    }

    void setPuntosLocal(Integer puntosLocal) {
        this.puntosLocal = puntosLocal;
    }

    Integer getPuntosVisitante() {
        return puntosVisitante;
    }

    void setPuntosVisitante(Integer puntosVisitante) {
        this.puntosVisitante = puntosVisitante;
    }

    String getMotivoSuspension() {
        return motivoSuspension;
    }

    void setMotivoSuspension(String motivoSuspension) {
        this.motivoSuspension = motivoSuspension;
    }
}
