package com.hoopsleague.domain.partido;

import com.hoopsleague.domain.shared.DatosInvalidosException;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Raíz del agregado. Referencia a los equipos <b>por identificador</b>, nunca por objeto:
 * un agregado, una transacción. Hace cumplir por sí mismo las invariantes que dependen
 * solo de su estado: RN-01 (equipos distintos) y RN-06 (no en el pasado) al programar, y
 * la máquina de estados (RN-08) en cada transición.
 *
 * <p>Las reglas que exigen consultar más allá del agregado —RN-05 (rosters suficientes) y
 * RN-02 (conflicto de agenda)— viven en {@code PartidoService}, no aquí.
 *
 * <p>El dominio no consulta el reloj: la fecha de referencia ({@code hoy}) entra como dato
 * para que RN-06 sea determinista y testeable en el borde "hoy".
 */
public class Partido {

    private final UUID id;
    private final UUID equipoLocalId;
    private final UUID equipoVisitanteId;
    private final LocalDate fecha;

    private EstadoPartido estado;
    private Marcador marcador;
    private String motivoSuspension;

    private Partido(UUID id, UUID equipoLocalId, UUID equipoVisitanteId, LocalDate fecha) {
        this.id = id;
        this.equipoLocalId = equipoLocalId;
        this.equipoVisitanteId = equipoVisitanteId;
        this.fecha = fecha;
        this.estado = EstadoPartido.PROGRAMADO;
    }

    /**
     * Programa un partido nuevo. Verifica RN-01 y RN-06; la validación de rosters (RN-05) y
     * de agenda (RN-02) es responsabilidad de la capa de aplicación, antes de llamar aquí.
     */
    public static Partido programar(UUID equipoLocalId, UUID equipoVisitanteId, LocalDate fecha, LocalDate hoy) {
        Objects.requireNonNull(equipoLocalId, "equipoLocalId");
        Objects.requireNonNull(equipoVisitanteId, "equipoVisitanteId");
        Objects.requireNonNull(fecha, "fecha");
        Objects.requireNonNull(hoy, "hoy");

        if (equipoLocalId.equals(equipoVisitanteId)) {   // RN-01
            throw new EquiposIdenticosException();
        }
        if (fecha.isBefore(hoy)) {                       // RN-06 (el presente se acepta)
            throw new FechaEnPasadoException(fecha);
        }
        return new Partido(UUID.randomUUID(), equipoLocalId, equipoVisitanteId, fecha);
    }

    /**
     * Reconstitución desde la base (Fase 4a). Recibe la identidad y el estado ya persistido y
     * no revalida: RN-01 y RN-06 se comprobaron al programar y la base los respalda. Restaura
     * el estado, el marcador y el motivo tal como salieron.
     */
    public static Partido reconstituir(PartidoSnapshot s) {
        Partido partido = new Partido(s.id(), s.equipoLocalId(), s.equipoVisitanteId(), s.fecha());
        partido.estado = s.estado();
        partido.marcador = s.marcador();
        partido.motivoSuspension = s.motivoSuspension();
        return partido;
    }

    /** PROGRAMADO → EN_CURSO. */
    public void iniciar() {
        exigirEstado(EstadoPartido.PROGRAMADO, "iniciar");
        this.estado = EstadoPartido.EN_CURSO;
    }

    /** EN_CURSO → FINALIZADO (RN-08). El {@link Marcador} ya llega validado (RN-07, RN-12). */
    public void registrarResultado(Marcador marcador) {
        exigirEstado(EstadoPartido.EN_CURSO, "registrar el resultado de");
        this.marcador = Objects.requireNonNull(marcador, "marcador");
        this.estado = EstadoPartido.FINALIZADO;
    }

    /** PROGRAMADO → SUSPENDIDO. El motivo es obligatorio. */
    public void suspender(String motivo) {
        exigirEstado(EstadoPartido.PROGRAMADO, "suspender");
        this.motivoSuspension = exigirMotivo(motivo);
        this.estado = EstadoPartido.SUSPENDIDO;
    }

    private void exigirEstado(EstadoPartido esperado, String accion) {
        if (this.estado != esperado) {
            throw new TransicionNoPermitidaException(this.estado, accion);
        }
    }

    private static String exigirMotivo(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new DatosInvalidosException("El motivo de suspensión no puede estar vacío");
        }
        return motivo.strip();
    }

    public UUID id() {
        return id;
    }

    public UUID equipoLocalId() {
        return equipoLocalId;
    }

    public UUID equipoVisitanteId() {
        return equipoVisitanteId;
    }

    public LocalDate fecha() {
        return fecha;
    }

    public EstadoPartido estado() {
        return estado;
    }

    public Optional<Marcador> marcador() {
        return Optional.ofNullable(marcador);
    }

    public Optional<String> motivoSuspension() {
        return Optional.ofNullable(motivoSuspension);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Partido otro && id.equals(otro.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
