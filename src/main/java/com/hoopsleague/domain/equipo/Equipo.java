package com.hoopsleague.domain.equipo;

import com.hoopsleague.domain.shared.DatosInvalidosException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Raíz del agregado. Contiene el roster y es la única puerta para modificarlo:
 * ninguna entidad interna se muta desde afuera. Hace cumplir por sí mismo las
 * invariantes que solo dependen de su propio estado: RN-03 (dorsal único entre
 * activos), RN-04 (máximo de activos) y RN-09 (la baja libera el dorsal).
 *
 * Las reglas que necesitan mirar más allá del agregado (RN-11 documento único en
 * la liga, RN-05 rosters suficientes) viven en la capa de aplicación, no aquí:
 * un agregado nunca recibe un repositorio.
 */
public class Equipo {

    static final int MAX_JUGADORES_ACTIVOS = 12;

    private final UUID id;
    private final String nombre;
    private final List<Jugador> jugadores;

    private Equipo(UUID id, String nombre) {
        this.id = Objects.requireNonNull(id, "id");
        this.nombre = exigirNoVacio(nombre);
        this.jugadores = new ArrayList<>();
    }

    /**
     * Crea un equipo nuevo con roster vacío. La creación genera la identidad y valida
     * las invariantes de alta. La otra puerta de entrada, {@code reconstituir} (Fase 4a),
     * recibe la identidad y confía en los datos que vienen de la base.
     */
    public static Equipo crear(String nombre) {
        return new Equipo(UUID.randomUUID(), nombre);
    }

    /**
     * Alta de un jugador en el roster. Verifica RN-04 y RN-03 (unicidad) antes de
     * crearlo; el rango del dorsal (RN-03) ya quedó garantizado al construir el {@link Dorsal}.
     */
    public Jugador agregarJugador(String nombre, String documento, Dorsal dorsal, Posicion posicion) {
        if (cantidadDeActivos() >= MAX_JUGADORES_ACTIVOS) {          // RN-04
            throw new RosterCompletoException(MAX_JUGADORES_ACTIVOS);
        }
        if (dorsalOcupadoPorActivo(dorsal)) {                        // RN-03 (unicidad)
            throw new DorsalOcupadoException(dorsal);
        }
        Jugador jugador = new Jugador(UUID.randomUUID(), nombre, documento, dorsal, posicion);
        jugadores.add(jugador);
        return jugador;
    }

    /**
     * RN-09: baja lógica. Al desactivarse, su dorsal deja de contar como ocupado.
     * Idempotente: dar de baja a un jugador ya inactivo no hace nada ni falla. Busca
     * por identidad sin filtrar por estado, porque un jugador dado de baja sigue
     * existiendo en el roster: un 404 sobre él mentiría sobre el recurso.
     */
    public void darDeBaja(UUID jugadorId) {
        Jugador jugador = jugadores.stream()
                .filter(j -> j.id().equals(jugadorId))
                .findFirst()
                .orElseThrow(() -> new JugadorNoEncontradoException(jugadorId));
        jugador.darDeBaja();
    }

    public int cantidadDeActivos() {
        return (int) jugadores.stream().filter(Jugador::estaActivo).count();
    }

    /** Vista de solo lectura del roster completo, incluidos los dados de baja. */
    public List<Jugador> jugadores() {
        return List.copyOf(jugadores);
    }

    public UUID id() {
        return id;
    }

    public String nombre() {
        return nombre;
    }

    private boolean dorsalOcupadoPorActivo(Dorsal dorsal) {
        return jugadores.stream()
                .filter(Jugador::estaActivo)
                .anyMatch(j -> j.dorsal().equals(dorsal));
    }

    private static String exigirNoVacio(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new DatosInvalidosException("El nombre del equipo no puede estar vacío");
        }
        return nombre.strip();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Equipo otro && id.equals(otro.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
