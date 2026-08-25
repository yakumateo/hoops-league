package com.hoopsleague.infrastructure.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Sonda de vida. Responde 200 sin tocar la base: sirve para "despertar" el servicio
 * (Render suspende las instancias inactivas del plan gratis) antes de una demo, sin
 * pagar el costo de una consulta a Postgres. No es un health check de dependencias.
 */
@RestController
@RequestMapping("/api/v1/salud")
@Tag(name = "Salud", description = "Sonda de vida del servicio")
class SaludController {

    @GetMapping
    @Operation(summary = "Verificar que el servicio responde (no consulta la base)")
    Map<String, String> salud() {
        return Map.of("estado", "OK");
    }
}
