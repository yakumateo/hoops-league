package com.hoopsleague.infrastructure.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entidad JPA de un equipo. Es un detalle de infraestructura, separado del agregado de dominio:
 * el mapper traduce entre ambos. El roster cuelga por {@code @OneToMany} con cascade total y
 * {@code orphanRemoval}, de modo que se persiste el equipo entero en una sola operación.
 * Sin {@code @Version}: el control de concurrencia lo hacen los índices parciales de la base.
 */
@Entity
@Table(name = "equipos")
class EquipoEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String ciudad;

    @OneToMany(mappedBy = "equipo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JugadorEntity> jugadores = new ArrayList<>();

    protected EquipoEntity() {
        // requerido por JPA
    }

    EquipoEntity(UUID id) {
        this.id = id;
    }

    void addJugador(JugadorEntity jugador) {
        jugador.setEquipo(this);
        this.jugadores.add(jugador);
    }

    UUID getId() {
        return id;
    }

    String getNombre() {
        return nombre;
    }

    void setNombre(String nombre) {
        this.nombre = nombre;
    }

    String getCiudad() {
        return ciudad;
    }

    void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    List<JugadorEntity> getJugadores() {
        return jugadores;
    }
}
