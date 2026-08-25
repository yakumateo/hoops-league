# Hoops League

API REST para administrar una liga amateur de básquetbol: equipos, rosters de jugadores,
programación de partidos y tabla de posiciones. MVP.

El contexto completo del proyecto (arquitectura, reglas de negocio, convenciones) está en
[`CLAUDE.md`](./CLAUDE.md).

## Stack

Java 21 · Spring Boot 4.1.1 · PostgreSQL 16 · Flyway · Maven.

## Desarrollo

```bash
docker compose up -d db   # PostgreSQL local (perfil dev, activo por defecto)
mvn spring-boot:run       # API en http://localhost:8080
mvn clean verify          # compila y corre todos los tests
```

Swagger UI en `http://localhost:8080/swagger-ui.html`.

## Decisiones de diseño

### `partidos.fecha` es `DATE`, no `TIMESTAMP`

RN-02 ("un equipo no puede tener dos partidos la misma fecha") opera a nivel día, así que el
tipo de dato sale de la regla de negocio y no de una costumbre. Limitación consciente: **no se
guarda la hora de inicio del partido.** Si la liga alguna vez necesitara programar por horario,
RN-02 tendría que redefinirse (por franja u horario, no por día) y el tipo pasaría a `TIMESTAMP`.

### IDs `UUID`

Los agregados se referencian por identificador. UUIDv4 inserta de forma aleatoria en el índice
B-tree y a gran volumen produce más divisiones de página; a la escala de una liga amateur es
irrelevante.

### La base respalda las invariantes del dominio

Las reglas viven en el dominio; la base actúa como red de seguridad. La migración `V1` respalda
RN-01, RN-03, RN-07, RN-11 y RN-12 (ver `src/main/resources/db/migration`). RN-02 y RN-05
necesitan consultar información fuera del agregado que se modifica, así que viven en la capa de
aplicación, no en la base.
