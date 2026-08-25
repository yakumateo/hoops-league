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
 * <p>Las reglas que necesitan mirar más allá del agregado (RN-11 documento único en
 * la liga, RN-05 rosters suficientes) viven en la capa de aplicación, no aquí:
 * un agregado nunca recibe un repositorio.
 *
 * <p>Dos puertas de entrada, dos garantías distintas: {@link #crear} genera identidad y
 * valida el alta; {@link #reconstituir} recibe la identidad y el estado ya persistido y
 * <b>no revalida</b> (los datos vienen de la base, donde se validaron al escribirse).
 */
public class Equipo {

    static final int MAX_JUGADORES_ACTIVOS = 12;

    private final UUID id;
    private final String nombre;
    private final String ciudad;
    private final List<Jugador> jugadores;

    private Equipo(UUID id, String nombre, String ciudad, List<Jugador> jugadores) {
        this.id = Objects.requireNonNull(id, "id");
        this.nombre = nombre;
        this.ciudad = ciudad;
        this.jugadores = jugadores;
    }

    /** Crea un equipo nuevo con roster vacío. Genera la identidad y valida las invariantes de alta. */
    public static Equipo crear(String nombre, String ciudad) {
        return new Equipo(
                UUID.randomUUID(),
                exigirNoVacio(nombre, "nombre"),
                exigirNoVacio(ciudad, "ciudad"),
                new ArrayList<>());
    }

    /**
     * Reconstitución desde la base (Fase 4a). Recibe la identidad y el roster completo —incluidos
     * los jugadores dados de baja— y confía en ellos. No revalida ni reordena: el estado entra
     * idéntico a como salió.
     */
    public static Equipo reconstituir(UUID id, String nombre, String ciudad, List<JugadorSnapshot> snapshots) {
        List<Jugador> jugadores = new ArrayList<>();
        for (JugadorSnapshot snapshot : snapshots) {
            jugadores.add(Jugador.reconstituir(snapshot));
        }
        return new Equipo(id, nombre, ciudad, jugadores);
    }

    /**
     * Alta de un jugador en el roster. Verifica RN-04 y RN-03 (unicidad) antes de
     * crearlo; el rango del dorsal (RN-03) ya quedó garantizado al construir el {@link Dorsal}.
     */
    public Jugador agregarJugador(String nombre, String apellido, String documento,
                                  Dorsal dorsal, Posicion posicion, Integer alturaCm) {
        if (cantidadDeActivos() >= MAX_JUGADORES_ACTIVOS) {          // RN-04
            throw new RosterCompletoException(MAX_JUGADORES_ACTIVOS);
        }
        if (dorsalOcupadoPorOtroActivo(dorsal, null)) {             // RN-03 (unicidad)
            throw new DorsalOcupadoException(dorsal);
        }
        Jugador jugador = Jugador.crear(nombre, apellido, documento, dorsal, posicion, alturaCm);
        jugadores.add(jugador);
        return jugador;
    }

    /**
     * HU-05: actualiza los datos de un jugador. La reasignación de dorsal es una operación de la
     * raíz, no un setter en {@link Jugador}: solo el equipo ve la unicidad entre activos (RN-03).
     * Asignar el dorsal que el jugador <b>ya tenía</b> se acepta —no colisiona consigo mismo—.
     */
    public void actualizarJugador(UUID jugadorId, String nombre, String apellido,
                                  Posicion posicion, Integer alturaCm, Dorsal dorsal) {
        Jugador jugador = buscar(jugadorId);
        if (dorsalOcupadoPorOtroActivo(dorsal, jugadorId)) {         // RN-03 (unicidad, excluyéndose a sí mismo)
            throw new DorsalOcupadoException(dorsal);
        }
        jugador.actualizar(nombre, apellido, posicion, alturaCm, dorsal);
    }

    /**
     * RN-09: baja lógica. Al desactivarse, su dorsal deja de contar como ocupado.
     * Idempotente: dar de baja a un jugador ya inactivo no hace nada ni falla. Busca
     * por identidad sin filtrar por estado, porque un jugador dado de baja sigue
     * existiendo en el roster: un 404 sobre él mentiría sobre el recurso.
     */
    public void darDeBaja(UUID jugadorId) {
        buscar(jugadorId).darDeBaja();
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

    public String ciudad() {
        return ciudad;
    }

    private Jugador buscar(UUID jugadorId) {
        return jugadores.stream()
                .filter(j -> j.id().equals(jugadorId))
                .findFirst()
                .orElseThrow(() -> new JugadorNoEncontradoException(jugadorId));
    }

    /** ¿El dorsal lo lleva algún activo distinto de {@code exceptoId} (que puede ser null)? */
    private boolean dorsalOcupadoPorOtroActivo(Dorsal dorsal, UUID exceptoId) {
        return jugadores.stream()
                .filter(Jugador::estaActivo)
                .filter(j -> !j.id().equals(exceptoId))
                .anyMatch(j -> j.dorsal().equals(dorsal));
    }

    private static String exigirNoVacio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new DatosInvalidosException("El campo '%s' del equipo no puede estar vacío".formatted(campo));
        }
        return valor.strip();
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
