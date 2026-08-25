package com.hoopsleague.infrastructure.rest;

import com.hoopsleague.application.partido.PartidoService;
import com.hoopsleague.domain.partido.Partido;
import com.hoopsleague.infrastructure.rest.dto.PaginaResponse;
import com.hoopsleague.infrastructure.rest.dto.PartidoResponse;
import com.hoopsleague.infrastructure.rest.dto.ProgramarPartidoRequest;
import com.hoopsleague.infrastructure.rest.dto.RegistrarResultadoRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/** Las transiciones del partido son recursos de acción (inicio, resultado), no un PATCH de estado. */
@RestController
@RequestMapping("/api/v1/partidos")
@Tag(name = "Partidos", description = "Programación y ciclo de vida de los partidos")
class PartidoController {

    private final PartidoService partidos;

    PartidoController(PartidoService partidos) {
        this.partidos = partidos;
    }

    @PostMapping
    @Operation(summary = "Programar un partido")
    ResponseEntity<PartidoResponse> programar(@Valid @RequestBody ProgramarPartidoRequest peticion,
                                              UriComponentsBuilder uri) {
        Partido partido = partidos.programar(peticion.equipoLocalId(), peticion.equipoVisitanteId(), peticion.fecha());
        URI ubicacion = uri.path("/api/v1/partidos/{id}").buildAndExpand(partido.id()).toUri();
        return ResponseEntity.created(ubicacion).body(PartidoResponse.from(partido));
    }

    @GetMapping
    @Operation(summary = "Listar partidos (paginado)")
    PaginaResponse<PartidoResponse> listar(@RequestParam(defaultValue = "0") int pagina,
                                           @RequestParam(defaultValue = "20") int tamano) {
        List<PartidoResponse> lista = partidos.listarPartidos().stream()
                .map(PartidoResponse::from)
                .toList();
        return PaginaResponse.de(lista, pagina, tamano);
    }

    @PostMapping("/{partidoId}/inicio")
    @Operation(summary = "Iniciar un partido (PROGRAMADO → EN_CURSO)")
    PartidoResponse iniciar(@PathVariable UUID partidoId) {
        return PartidoResponse.from(partidos.iniciar(partidoId));
    }

    @PostMapping("/{partidoId}/resultado")
    @Operation(summary = "Registrar el resultado (EN_CURSO → FINALIZADO)")
    PartidoResponse registrarResultado(@PathVariable UUID partidoId,
                                       @Valid @RequestBody RegistrarResultadoRequest peticion) {
        return PartidoResponse.from(
                partidos.registrarResultado(partidoId, peticion.puntosLocal(), peticion.puntosVisitante()));
    }
}
