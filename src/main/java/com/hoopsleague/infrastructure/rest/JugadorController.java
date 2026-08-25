package com.hoopsleague.infrastructure.rest;

import com.hoopsleague.application.roster.RosterService;
import com.hoopsleague.domain.equipo.Jugador;
import com.hoopsleague.domain.equipo.Posicion;
import com.hoopsleague.infrastructure.rest.dto.ActualizarJugadorRequest;
import com.hoopsleague.infrastructure.rest.dto.EstadoJugadorFiltro;
import com.hoopsleague.infrastructure.rest.dto.JugadorResponse;
import com.hoopsleague.infrastructure.rest.dto.PaginaResponse;
import com.hoopsleague.infrastructure.rest.dto.RegistrarJugadorRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Los jugadores cuelgan del equipo porque no existen fuera de él: la ruta refleja el límite del
 * agregado. El filtrado, el orden y la paginación del listado se resuelven aquí, sobre el roster
 * ya cargado.
 */
@RestController
@RequestMapping("/api/v1/equipos/{equipoId}/jugadores")
@Tag(name = "Jugadores", description = "Roster de un equipo: alta, consulta, actualización y baja")
class JugadorController {

    private final RosterService roster;

    JugadorController(RosterService roster) {
        this.roster = roster;
    }

    @PostMapping
    @Operation(summary = "Registrar un jugador en el roster")
    ResponseEntity<JugadorResponse> registrar(@PathVariable UUID equipoId,
                                              @Valid @RequestBody RegistrarJugadorRequest peticion,
                                              UriComponentsBuilder uri) {
        Jugador jugador = roster.registrarJugador(equipoId, peticion.nombre(), peticion.apellido(),
                peticion.documento(), peticion.dorsal(), peticion.posicion(), peticion.alturaCm());
        URI ubicacion = uri.path("/api/v1/equipos/{e}/jugadores/{j}")
                .buildAndExpand(equipoId, jugador.id()).toUri();
        return ResponseEntity.created(ubicacion).body(JugadorResponse.from(jugador));
    }

    @GetMapping
    @Operation(summary = "Listar jugadores (filtra por posición y estado; ordena por dorsal o apellido)")
    PaginaResponse<JugadorResponse> listar(@PathVariable UUID equipoId,
                                           @RequestParam(required = false) Posicion posicion,
                                           @RequestParam(required = false) EstadoJugadorFiltro estado,
                                           @RequestParam(defaultValue = "dorsal") String orden,
                                           @RequestParam(defaultValue = "asc") String direccion,
                                           @RequestParam(defaultValue = "0") int pagina,
                                           @RequestParam(defaultValue = "20") int tamano) {
        Boolean activo = estado == EstadoJugadorFiltro.BAJA ? Boolean.FALSE : Boolean.TRUE;
        List<JugadorResponse> jugadores = roster.listarJugadores(equipoId, posicion, activo).stream()
                .sorted(ordenar(orden, direccion))
                .map(JugadorResponse::from)
                .toList();
        return PaginaResponse.de(jugadores, pagina, tamano);
    }

    @GetMapping("/{jugadorId}")
    @Operation(summary = "Consultar un jugador del equipo")
    JugadorResponse obtener(@PathVariable UUID equipoId, @PathVariable UUID jugadorId) {
        return JugadorResponse.from(roster.obtenerJugador(equipoId, jugadorId));
    }

    @PutMapping("/{jugadorId}")
    @Operation(summary = "Actualizar los datos de un jugador (el documento no es modificable)")
    JugadorResponse actualizar(@PathVariable UUID equipoId, @PathVariable UUID jugadorId,
                               @Valid @RequestBody ActualizarJugadorRequest peticion) {
        Jugador jugador = roster.actualizarJugador(equipoId, jugadorId, peticion.nombre(), peticion.apellido(),
                peticion.posicion(), peticion.alturaCm(), peticion.dorsal());
        return JugadorResponse.from(jugador);
    }

    @DeleteMapping("/{jugadorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Dar de baja a un jugador (baja lógica, idempotente)")
    void darDeBaja(@PathVariable UUID equipoId, @PathVariable UUID jugadorId) {
        roster.darDeBajaJugador(equipoId, jugadorId);
    }

    /** Orden por dorsal (por defecto) o por apellido; ascendente salvo que se pida descendente. */
    private static Comparator<Jugador> ordenar(String orden, String direccion) {
        Comparator<Jugador> comparador = "apellido".equalsIgnoreCase(orden)
                ? Comparator.comparing(Jugador::apellido, String.CASE_INSENSITIVE_ORDER)
                : Comparator.comparingInt(j -> j.dorsal().numero());
        return "desc".equalsIgnoreCase(direccion) ? comparador.reversed() : comparador;
    }
}
