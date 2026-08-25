package com.hoopsleague.domain.equipo;

import com.hoopsleague.domain.shared.DatosInvalidosException;

import java.util.Objects;
import java.util.UUID;

/**
 * Jugador dentro del roster de un {@link Equipo}. Es una entidad del agregado, no
 * su raíz: no existe fuera del equipo y solo el equipo lo crea o lo da de baja.
 * Su identidad es el {@code id}; dos jugadores son iguales si comparten identidad.
 */
public class Jugador {

    private final UUID id;
    private final String nombre;
    private final String documento;
    private final Dorsal dorsal;
    private final Posicion posicion;
    private boolean activo;

    Jugador(UUID id, String nombre, String documento, Dorsal dorsal, Posicion posicion) {
        this.id = Objects.requireNonNull(id, "id");
        this.nombre = exigirNoVacio(nombre, "nombre");
        this.documento = exigirNoVacio(documento, "documento");
        this.dorsal = Objects.requireNonNull(dorsal, "dorsal");
        this.posicion = Objects.requireNonNull(posicion, "posicion");
        this.activo = true;
    }

    /** RN-09: dar de baja a un jugador lo desactiva y libera su dorsal para el equipo. */
    void darDeBaja() {
        this.activo = false;
    }

    private static String exigirNoVacio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new DatosInvalidosException("El campo '%s' no puede estar vacío".formatted(campo));
        }
        return valor.strip();
    }

    public UUID id() {
        return id;
    }

    public String nombre() {
        return nombre;
    }

    public String documento() {
        return documento;
    }

    public Dorsal dorsal() {
        return dorsal;
    }

    public Posicion posicion() {
        return posicion;
    }

    public boolean estaActivo() {
        return activo;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Jugador otro && id.equals(otro.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
