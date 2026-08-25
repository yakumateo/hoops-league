package com.hoopsleague.infrastructure.rest;

import com.hoopsleague.application.roster.RosterService;
import com.hoopsleague.domain.equipo.Equipo;
import com.hoopsleague.infrastructure.rest.dto.CrearEquipoRequest;
import com.hoopsleague.infrastructure.rest.dto.EquipoResumenResponse;
import com.hoopsleague.infrastructure.rest.dto.PaginaResponse;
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
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/equipos")
@Tag(name = "Equipos", description = "Registro y consulta de equipos de la liga")
class EquipoController {

    private final RosterService roster;

    EquipoController(RosterService roster) {
        this.roster = roster;
    }

    @PostMapping
    @Operation(summary = "Registrar un equipo")
    ResponseEntity<EquipoResumenResponse> crear(@Valid @RequestBody CrearEquipoRequest peticion,
                                                UriComponentsBuilder uri) {
        Equipo equipo = roster.crearEquipo(peticion.nombre(), peticion.ciudad());
        URI ubicacion = uri.path("/api/v1/equipos/{id}").buildAndExpand(equipo.id()).toUri();
        return ResponseEntity.created(ubicacion).body(EquipoResumenResponse.from(equipo));
    }

    @GetMapping
    @Operation(summary = "Listar equipos (paginado, ordenado por nombre)")
    PaginaResponse<EquipoResumenResponse> listar(@RequestParam(defaultValue = "0") int pagina,
                                                 @RequestParam(defaultValue = "20") int tamano) {
        List<EquipoResumenResponse> equipos = roster.listarEquipos().stream()
                .map(EquipoResumenResponse::from)
                .sorted(Comparator.comparing(EquipoResumenResponse::nombre, String.CASE_INSENSITIVE_ORDER))
                .toList();
        return PaginaResponse.de(equipos, pagina, tamano);
    }

    @GetMapping("/{equipoId}")
    @Operation(summary = "Consultar un equipo por id")
    EquipoResumenResponse obtener(@PathVariable UUID equipoId) {
        return EquipoResumenResponse.from(roster.obtenerEquipo(equipoId));
    }
}
