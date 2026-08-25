package com.hoopsleague.infrastructure.persistence;

import com.hoopsleague.domain.equipo.Posicion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

/**
 * Entidad JPA de un jugador. Vive dentro del agregado {@code Equipo} y no se guarda por su
 * cuenta: se persiste en cascada desde {@link EquipoEntity}. Reutiliza el enum de dominio
 * {@link Posicion} (infraestructura depende de dominio, nunca al revés).
 */
@Entity
@Table(name = "jugadores")
class JugadorEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipo_id", nullable = false)
    private EquipoEntity equipo;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellido;

    @Column(nullable = false)
    private String documento;

    @Column(nullable = false)
    private short dorsal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Posicion posicion;

    @Column(name = "altura_cm")
    private Short alturaCm;

    @Column(nullable = false)
    private boolean activo;

    protected JugadorEntity() {
        // requerido por JPA
    }

    UUID getId() {
        return id;
    }

    void setId(UUID id) {
        this.id = id;
    }

    void setEquipo(EquipoEntity equipo) {
        this.equipo = equipo;
    }

    String getNombre() {
        return nombre;
    }

    void setNombre(String nombre) {
        this.nombre = nombre;
    }

    String getApellido() {
        return apellido;
    }

    void setApellido(String apellido) {
        this.apellido = apellido;
    }

    String getDocumento() {
        return documento;
    }

    void setDocumento(String documento) {
        this.documento = documento;
    }

    short getDorsal() {
        return dorsal;
    }

    void setDorsal(short dorsal) {
        this.dorsal = dorsal;
    }

    Posicion getPosicion() {
        return posicion;
    }

    void setPosicion(Posicion posicion) {
        this.posicion = posicion;
    }

    Short getAlturaCm() {
        return alturaCm;
    }

    void setAlturaCm(Short alturaCm) {
        this.alturaCm = alturaCm;
    }

    boolean isActivo() {
        return activo;
    }

    void setActivo(boolean activo) {
        this.activo = activo;
    }
}
