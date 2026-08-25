/**
 * hoops-league — Modelo C4
 *
 * Renderizar en https://structurizr.com/dsl (pegar este archivo) o con el CLI:
 *   structurizr-cli export -workspace workspace.dsl -format plantuml
 *
 * Vistas incluidas:
 *   1. contexto      — quién usa el sistema y con qué interactúa
 *   2. contenedores  — unidades desplegables
 *   3. componentes   — estructura interna de la API (arquitectura hexagonal)
 *   4. despliegue    — dónde corre cada contenedor en producción
 */

workspace "hoops-league" "Sistema de gestión de una liga amateur de básquetbol" {

    model {

        // ─────────────────────────────────────────────────────────────
        // Actores
        // ─────────────────────────────────────────────────────────────

        admin = person "Administrador de liga" "Gestiona equipos, rosters, programación de partidos y resultados. Único usuario del MVP."

        // ─────────────────────────────────────────────────────────────
        // Sistema
        // ─────────────────────────────────────────────────────────────

        hoopsLeague = softwareSystem "hoops-league" "Centraliza el registro de equipos y rosters, la programación de partidos y el cálculo de la tabla de posiciones." {

            api = container "API REST" "Expone las operaciones de la liga y hace cumplir las reglas de negocio." "Java 21, Spring Boot 4" {

                // ── Adaptadores de entrada ───────────────────────────
                // Traducen HTTP a llamadas de casos de uso. No contienen
                // lógica de negocio: solo mapean, delegan y responden.

                equipoController = component "EquipoController" "Alta y consulta de equipos." "Spring MVC"

                jugadorController = component "JugadorController" "CRUD de jugadores dentro del roster de un equipo. Es el CRUD principal del sistema." "Spring MVC"

                partidoController = component "PartidoController" "Programación de partidos y transiciones de estado (inicio, resultado)." "Spring MVC"

                tablaController = component "TablaPosicionesController" "Consulta de la tabla de posiciones." "Spring MVC"

                manejadorErrores = component "ManejadorGlobalErrores" "Traduce excepciones de dominio y de validación a respuestas problem+json (RFC 7807)." "Spring @RestControllerAdvice"

                // ── Capa de aplicación ───────────────────────────────
                // Orquesta casos de uso. Aquí viven las reglas que
                // necesitan consultar más de un agregado.

                rosterService = component "RosterService" "Casos de uso de equipos y jugadores. Verifica RN-11 (documento único en la liga) consultando toda la liga antes de delegar en el agregado." "Spring @Service"

                partidoService = component "PartidoService" "Casos de uso de partidos. Verifica RN-02 (conflicto de agenda) y RN-05 (rosters suficientes) antes de construir el agregado." "Spring @Service"

                tablaQuery = component "TablaPosicionesQuery" "Calcula la tabla desde los partidos finalizados. Lectura pura: no pasa por los agregados." "Spring @Service"

                // ── Dominio ──────────────────────────────────────────
                // Sin dependencias hacia el framework ni hacia la
                // persistencia. Define los puertos que implementan los
                // adaptadores de salida.

                agregadoEquipo = component "Agregado Equipo" "Raíz que contiene el roster. Hace cumplir RN-03 (dorsal único y en rango), RN-04 (máximo 12 activos) y RN-09 (la baja libera el dorsal)." "Java puro"

                agregadoPartido = component "Agregado Partido" "Raíz con máquina de estados. Hace cumplir RN-01 (equipos distintos), RN-06 (fecha futura), RN-07 (sin empates) y RN-08 (transiciones legales). Referencia a los equipos por identificador, no por objeto." "Java puro"

                // ── Adaptadores de salida ────────────────────────────
                // Implementan los puertos definidos en el dominio.
                // La dependencia apunta hacia adentro: el dominio no
                // sabe que existe JPA.

                equipoRepositoryAdapter = component "EquipoRepositoryAdapter" "Implementa el puerto EquipoRepository. Traduce entre el agregado y el modelo de persistencia." "Spring Data JPA"

                partidoRepositoryAdapter = component "PartidoRepositoryAdapter" "Implementa el puerto PartidoRepository." "Spring Data JPA"
            }

            db = container "Base de datos" "Persiste equipos, rosters y partidos. Respalda las invariantes con restricciones e índices parciales." "PostgreSQL 16" {
                tags "Database"
            }
        }

        // ─────────────────────────────────────────────────────────────
        // Relaciones de nivel alto
        // ─────────────────────────────────────────────────────────────

        admin -> hoopsLeague "Administra la liga"
        admin -> api "Consume la API documentada en Swagger UI" "HTTPS / JSON"
        api -> db "Lee y escribe" "JDBC / TLS"

        // ─────────────────────────────────────────────────────────────
        // Relaciones entre componentes
        // ─────────────────────────────────────────────────────────────

        // Entrada → aplicación
        equipoController -> rosterService "Delega"
        jugadorController -> rosterService "Delega"
        partidoController -> partidoService "Delega"
        tablaController -> tablaQuery "Delega"

        // Aplicación → dominio
        rosterService -> agregadoEquipo "Carga y muta"
        partidoService -> agregadoPartido "Construye y muta"
        partidoService -> agregadoEquipo "Solo lectura: valida RN-05 (mínimo 5 activos por equipo)"

        // Aplicación → puertos de salida
        rosterService -> equipoRepositoryAdapter "Persiste vía puerto EquipoRepository"
        partidoService -> partidoRepositoryAdapter "Persiste vía puerto PartidoRepository"
        partidoService -> equipoRepositoryAdapter "Consulta vía puerto EquipoRepository"
        // La tabla se calcula en Java sobre los puertos existentes: no hay proyección SQL dedicada.
        tablaQuery -> equipoRepositoryAdapter "Lee equipos vía puerto EquipoRepository"
        tablaQuery -> partidoRepositoryAdapter "Lee partidos finalizados vía puerto PartidoRepository"

        // Salida → base de datos
        equipoRepositoryAdapter -> db "Lee y escribe" "JDBC"
        partidoRepositoryAdapter -> db "Lee y escribe" "JDBC"

        // Manejo transversal de errores
        manejadorErrores -> agregadoEquipo "Traduce sus excepciones a problem+json"
        manejadorErrores -> agregadoPartido "Traduce sus excepciones a problem+json"

        // ─────────────────────────────────────────────────────────────
        // Despliegue
        // ─────────────────────────────────────────────────────────────
        // Vista opcional. Si el enunciado no pide detalle de infraestructura,
        // se puede eliminar este bloque junto con su vista sin afectar el resto.

        deploymentEnvironment "Producción" {

            deploymentNode "Google Cloud Platform" "" "Región us-central1 (elegible para el nivel gratuito)" {

                deploymentNode "Cloud Run" "" "Contenedor gestionado, escala a cero cuando no hay tráfico" {
                    apiInstance = containerInstance api
                }
            }

            deploymentNode "Neon" "" "PostgreSQL serverless, suspende la compute tras 5 minutos inactiva" {
                dbInstance = containerInstance db
            }
        }
    }

    views {

        systemContext hoopsLeague "contexto" "Nivel 1 — Contexto del sistema" {
            include *
            autolayout lr
        }

        container hoopsLeague "contenedores" "Nivel 2 — Contenedores" {
            include *
            autolayout lr
        }

        component api "componentes" "Nivel 3 — Componentes de la API. Las flechas cruzan de afuera hacia adentro: los adaptadores dependen del dominio, nunca al revés." {
            include *
            autolayout tb
        }

        deployment hoopsLeague "Producción" "despliegue" "Infraestructura de producción" {
            include *
            autolayout lr
        }

        styles {
            element "Person" {
                shape person
                background #1168bd
                color #ffffff
            }
            element "Software System" {
                background #1168bd
                color #ffffff
            }
            element "Container" {
                background #438dd5
                color #ffffff
            }
            element "Component" {
                background #85bbf0
                color #000000
            }
            element "Database" {
                shape cylinder
            }
        }

        theme default
    }
}
