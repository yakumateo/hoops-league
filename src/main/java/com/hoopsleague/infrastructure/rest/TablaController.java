package com.hoopsleague.infrastructure.rest;

import com.hoopsleague.application.tabla.TablaPosicionesQuery;
import com.hoopsleague.infrastructure.rest.dto.FilaTablaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tabla-posiciones")
@Tag(name = "Tabla de posiciones", description = "Clasificación calculada sobre los partidos finalizados")
class TablaController {

    private final TablaPosicionesQuery tabla;

    TablaController(TablaPosicionesQuery tabla) {
        this.tabla = tabla;
    }

    @GetMapping
    @Operation(summary = "Consultar la tabla de posiciones")
    List<FilaTablaResponse> consultar() {
        return tabla.calcular().stream().map(FilaTablaResponse::from).toList();
    }
}
