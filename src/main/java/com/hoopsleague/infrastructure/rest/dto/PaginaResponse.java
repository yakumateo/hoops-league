package com.hoopsleague.infrastructure.rest.dto;

import java.util.List;

/**
 * Envoltura de paginación propia. Se prefiere a serializar un {@code Page} de Spring Data, cuya
 * forma JSON no es estable entre versiones. La paginación se resuelve en memoria: a la escala de
 * esta liga la diferencia con paginar en SQL es nula.
 */
public record PaginaResponse<T>(List<T> contenido, int pagina, int tamano, long total) {

    public static <T> PaginaResponse<T> de(List<T> todos, int pagina, int tamano) {
        int paginaSegura = Math.max(pagina, 0);
        int tamanoSeguro = tamano <= 0 ? 20 : tamano;
        int desde = Math.min(paginaSegura * tamanoSeguro, todos.size());
        int hasta = Math.min(desde + tamanoSeguro, todos.size());
        return new PaginaResponse<>(List.copyOf(todos.subList(desde, hasta)), paginaSegura, tamanoSeguro, todos.size());
    }
}
