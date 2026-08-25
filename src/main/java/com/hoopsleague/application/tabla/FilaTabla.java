package com.hoopsleague.application.tabla;

import java.util.UUID;

/**
 * Una fila de la tabla de posiciones (RN-10). Inmutable: el {@link TablaPosicionesQuery} la
 * arma ya calculada. La diferencia y los puntos se derivan del resto, pero se guardan resueltos
 * para que quien la consuma no tenga que recomputarlos.
 */
public record FilaTabla(
        UUID equipoId,
        String nombre,
        int jugados,
        int ganados,
        int perdidos,
        int puntosFavor,
        int puntosContra,
        int diferencia,
        int puntos) {
}
