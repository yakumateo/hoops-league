# hoops-league

[![CI](https://github.com/yakumateo/hoops-league/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/yakumateo/hoops-league/actions/workflows/ci.yml)

API REST para administrar una liga amateur de básquet: equipos, jugadores, partidos y tabla de posiciones. Es un MVP
individual con arquitectura hexagonal.

![Tabla de posiciones con los datos de ejemplo](docs/tabla-posiciones.png)

**Stack:** Java 21 · Spring Boot 4 · PostgreSQL 16 · Flyway · Testcontainers · Docker · GitHub Actions

## Arquitectura

```mermaid
flowchart LR
    HTTP[Controladores REST] --> APP[Servicios de aplicación] --> DOM[Dominio: Equipo y Partido]
    JPA[Adaptadores JPA] -. implementan los puertos .-> DOM
    JPA --> DB[(PostgreSQL)]
```

- **El dominio no depende de Spring ni de JPA.** Define los puertos y los adaptadores los implementan.
- **Cada regla vive donde puede cumplirse.** El agregado `Equipo` cuida los dorsales únicos y el máximo de 12 jugadores
  activos. Lo que exige mirar más de un agregado, como los cruces de fechas, está en la capa de aplicación.
- **`Partido` es una máquina de estados.** Solo se registra un resultado si el partido está en curso, y no hay empates.
- **La base de datos es la segunda barrera.** Restricciones e índices parciales respaldan las reglas principales.

El modelo C4 está en [`docs/c4/workspace.dsl`](docs/c4/workspace.dsl).

## Cómo ejecutarlo

Necesitas JDK 21, Maven y Docker.

```bash
docker compose up -d db   # PostgreSQL local
mvn spring-boot:run       # http://localhost:8080
mvn clean verify          # pruebas unitarias y de integración
```

La base arranca con datos de ejemplo. La tabla de posiciones se ve en `http://localhost:8080` y Swagger UI en
`http://localhost:8080/swagger-ui.html`.

## API

| Método | Ruta | Qué hace |
|---|---|---|
| `POST` `GET` | `/api/v1/equipos` | Crear y listar equipos |
| `GET` | `/api/v1/equipos/{id}` | Ver un equipo |
| `POST` `GET` | `/api/v1/equipos/{id}/jugadores` | Agregar y listar jugadores |
| `GET` `PUT` `DELETE` | `/api/v1/equipos/{id}/jugadores/{jugadorId}` | Ver, editar y dar de baja |
| `POST` `GET` | `/api/v1/partidos` | Programar y listar partidos |
| `POST` | `/api/v1/partidos/{id}/inicio` | Iniciar un partido |
| `POST` | `/api/v1/partidos/{id}/resultado` | Registrar el resultado |
| `GET` | `/api/v1/tabla-posiciones` | Tabla de posiciones |

Los errores siguen el formato Problem Details (RFC 7807).

## Límites del MVP

- No hay autenticación: asume un solo administrador de confianza.
- Maneja una sola temporada.
- Los partidos se programan por día, sin hora.
- Un resultado registrado no se puede corregir.
- La suspensión de partidos existe en el dominio, pero la API todavía no la expone.

## Autor

[Yaku Mateo Guzmán](https://github.com/yakumateo)
