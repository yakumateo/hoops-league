package com.hoopsleague.domain.equipo;

import com.hoopsleague.domain.shared.DatosInvalidosException;

import java.util.Objects;
import java.util.UUID;

/**
 * Jugador dentro del roster de un {@link Equipo}. Es una entidad del agregado, no
 * su raíz: no existe fuera del equipo y solo el equipo lo crea, lo actualiza o lo da
 * de baja. Su identidad es el {@code id}; dos jugadores son iguales si comparten identidad.
 *
 * <p>El estado mutable (nombre, apellido, dorsal, posición, altura, activo) solo se cambia
 * a través de métodos con visibilidad de paquete, que la raíz {@link Equipo} invoca tras
 * hacer cumplir las invariantes que le competen (RN-03). El documento y el id son inmutables:
 * el documento no se corrige (HU-05) y la identidad no cambia nunca.
 */
public class Jugador {

    private final UUID id;
    private String nombre;
    private String apellido;
    private final String documento;
    private Dorsal dorsal;
    private Posicion posicion;
    private Integer alturaCm;
    private boolean activo;

    private Jugador(UUID id, String nombre, String apellido, String documento,
                    Dorsal dorsal, Posicion posicion, Integer alturaCm, boolean activo) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.documento = documento;
        this.dorsal = dorsal;
        this.posicion = posicion;
        this.alturaCm = alturaCm;
        this.activo = activo;
    }

    /** Alta de un jugador nuevo: genera identidad, valida formato y queda activo. */
    static Jugador crear(String nombre, String apellido, String documento,
                         Dorsal dorsal, Posicion posicion, Integer alturaCm) {
        return new Jugador(
                UUID.randomUUID(),
                exigirNoVacio(nombre, "nombre"),
                exigirNoVacio(apellido, "apellido"),
                exigirNoVacio(documento, "documento"),
                Objects.requireNonNull(dorsal, "dorsal"),
                Objects.requireNonNull(posicion, "posicion"),
                exigirAlturaValida(alturaCm),
                true);
    }

    /**
     * Reconstitución desde la base (Fase 4a): recibe el estado ya persistido y no revalida
     * invariantes de negocio. Los datos vienen de donde se validaron al escribirse.
     */
    static Jugador reconstituir(JugadorSnapshot s) {
        return new Jugador(s.id(), s.nombre(), s.apellido(), s.documento(),
                Dorsal.de(s.dorsal()), s.posicion(), s.alturaCm(), s.activo());
    }

    /**
     * HU-05: actualiza los datos editables. El documento no se toca. La unicidad del dorsal
     * entre activos (RN-03) ya la verificó la raíz antes de llamar aquí.
     */
    void actualizar(String nombre, String apellido, Posicion posicion, Integer alturaCm, Dorsal dorsal) {
        this.nombre = exigirNoVacio(nombre, "nombre");
        this.apellido = exigirNoVacio(apellido, "apellido");
        this.posicion = Objects.requireNonNull(posicion, "posicion");
        this.alturaCm = exigirAlturaValida(alturaCm);
        this.dorsal = Objects.requireNonNull(dorsal, "dorsal");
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

    private static Integer exigirAlturaValida(Integer alturaCm) {
        if (alturaCm == null) {
            return null; // la altura es opcional
        }
        if (alturaCm < 100 || alturaCm > 260) {
            throw new DatosInvalidosException(
                    "La altura debe estar entre 100 y 260 cm, fue %d".formatted(alturaCm));
        }
        return alturaCm;
    }

    public UUID id() {
        return id;
    }

    public String nombre() {
        return nombre;
    }

    public String apellido() {
        return apellido;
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

    /** Altura en centímetros; puede no estar registrada. */
    public Integer alturaCm() {
        return alturaCm;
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
