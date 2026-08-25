package com.hoopsleague.infrastructure.rest.dto;

import com.hoopsleague.domain.equipo.Equipo;

import java.util.UUID;

/** Vista de un equipo: nombre, ciudad y cuántos jugadores activos tiene (HU-02). */
public record EquipoResumenResponse(UUID id, String nombre, String ciudad, int jugadoresActivos) {

    public static EquipoResumenResponse from(Equipo equipo) {
        return new EquipoResumenResponse(equipo.id(), equipo.nombre(), equipo.ciudad(), equipo.cantidadDeActivos());
    }
}
