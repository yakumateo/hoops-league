package com.hoopsleague.infrastructure.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hoopsleague.infrastructure.IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * CRUD de jugadores de punta a punta, sobre PostgreSQL real. Ejercita el recorrido HTTP completo
 * y verifica que los índices parciales de la base hacen lo suyo: el dorsal y el documento son
 * únicos entre activos, pero una baja los libera.
 */
@AutoConfigureMockMvc
class JugadorCrudIT extends IntegrationTestBase {

    @Autowired
    private MockMvc mvc;

    // Solo para leer el id de la respuesta; no requiere el bean de Spring.
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void alta_consulta_actualizacion_y_baja_de_un_jugador() throws Exception {
        UUID equipo = crearEquipo("Celtics", "Boston");

        // Alta
        UUID jugador = crearJugador(equipo, "Jayson", "Tatum", "DOC-0", 0, "ALERO", 203);

        // Consulta individual
        mvc.perform(get("/api/v1/equipos/{e}/jugadores/{j}", equipo, jugador))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dorsal").value(0))
                .andExpect(jsonPath("$.apellido").value("Tatum"))
                .andExpect(jsonPath("$.activo").value(true));

        // Listado: por defecto solo activos
        mvc.perform(get("/api/v1/equipos/{e}/jugadores", equipo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.contenido[0].apellido").value("Tatum"));

        // Actualización: cambia dorsal y nombre (el documento no se toca)
        mvc.perform(put("/api/v1/equipos/{e}/jugadores/{j}", equipo, jugador)
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"nombre":"Jayson","apellido":"Tatum Jr","posicion":"ALA_PIVOT","alturaCm":204,"dorsal":9}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dorsal").value(9))
                .andExpect(jsonPath("$.apellido").value("Tatum Jr"));

        // Baja lógica → 204
        mvc.perform(delete("/api/v1/equipos/{e}/jugadores/{j}", equipo, jugador))
                .andExpect(status().isNoContent());

        // Ya no aparece entre activos...
        mvc.perform(get("/api/v1/equipos/{e}/jugadores", equipo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0));

        // ...pero sigue siendo consultable filtrando por baja
        mvc.perform(get("/api/v1/equipos/{e}/jugadores", equipo).param("estado", "BAJA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.contenido[0].activo").value(false));

        // La baja es idempotente
        mvc.perform(delete("/api/v1/equipos/{e}/jugadores/{j}", equipo, jugador))
                .andExpect(status().isNoContent());
    }

    @Test
    void los_indices_parciales_hacen_unico_el_dorsal_y_el_documento_entre_activos() throws Exception {
        UUID equipoA = crearEquipo("Heat", "Miami");
        UUID equipoB = crearEquipo("Magic", "Orlando");

        crearJugador(equipoA, "Jimmy", "Butler", "DOC-A", 22, "ALERO", 201);

        // Mismo dorsal que un activo del mismo equipo → 409 dorsal-ocupado
        mvc.perform(post("/api/v1/equipos/{e}/jugadores", equipoA)
                        .contentType(APPLICATION_JSON)
                        .content(jugadorJson("Otro", "Jugador", "DOC-B", 22, "BASE", 190)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("dorsal-ocupado"));

        // Documento ya activo en otro equipo de la liga → 409 documento-ya-activo
        mvc.perform(post("/api/v1/equipos/{e}/jugadores", equipoB)
                        .contentType(APPLICATION_JSON)
                        .content(jugadorJson("Jimmy", "Clon", "DOC-A", 5, "BASE", 201)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("documento-ya-activo"));

        // Dorsal fuera de rango → 400 datos-invalidos (RN-03, rango)
        mvc.perform(post("/api/v1/equipos/{e}/jugadores", equipoA)
                        .contentType(APPLICATION_JSON)
                        .content(jugadorJson("Fuera", "Rango", "DOC-C", 100, "PIVOT", 210)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("datos-invalidos"));
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private UUID crearEquipo(String nombre, String ciudad) throws Exception {
        String cuerpo = mvc.perform(post("/api/v1/equipos")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"nombre":"%s","ciudad":"%s"}
                                """.formatted(nombre, ciudad)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return UUID.fromString(mapper.readTree(cuerpo).get("id").asText());
    }

    private UUID crearJugador(UUID equipo, String nombre, String apellido, String documento,
                              int dorsal, String posicion, int alturaCm) throws Exception {
        String cuerpo = mvc.perform(post("/api/v1/equipos/{e}/jugadores", equipo)
                        .contentType(APPLICATION_JSON)
                        .content(jugadorJson(nombre, apellido, documento, dorsal, posicion, alturaCm)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return UUID.fromString(mapper.readTree(cuerpo).get("id").asText());
    }

    private String jugadorJson(String nombre, String apellido, String documento,
                               int dorsal, String posicion, int alturaCm) {
        return """
                {"nombre":"%s","apellido":"%s","documento":"%s","dorsal":%d,"posicion":"%s","alturaCm":%d}
                """.formatted(nombre, apellido, documento, dorsal, posicion, alturaCm);
    }
}
