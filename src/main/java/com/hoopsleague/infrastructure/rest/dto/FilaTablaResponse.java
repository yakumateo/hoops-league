package com.hoopsleague.infrastructure.rest.dto;

import com.hoopsleague.application.tabla.FilaTabla;

import java.util.UUID;

/** Una fila de la tabla de posiciones tal como se expone en la API (HU-09). */
public record FilaTablaResponse(
        UUID equipoId,
        String nombre,
        int jugados,
        int ganados,
        int perdidos,
        int puntosFavor,
        int puntosContra,
        int diferencia,
        int puntos) {

    public static FilaTablaResponse from(FilaTabla fila) {
        return new FilaTablaResponse(
                fila.equipoId(), fila.nombre(), fila.jugados(), fila.ganados(), fila.perdidos(),
                fila.puntosFavor(), fila.puntosContra(), fila.diferencia(), fila.puntos());
    }
}
