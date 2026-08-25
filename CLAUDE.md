# CLAUDE.md

Contexto del proyecto para Claude Code. Leer antes de escribir código.

---

## Qué es esto

API REST para administrar una liga amateur de básquetbol: equipos, rosters de jugadores,
programación de partidos y tabla de posiciones. Es un MVP para una entrevista técnica.

**El criterio de calidad es "pequeño pero bien trabajado", no "completo".** Si dudas entre
agregar una capacidad y mantener el alcance, mantén el alcance.

---

## Stack

| Elemento | Elección |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot 4.1.1 |
| Build | Maven |
| Base de datos | PostgreSQL 16 |
| Migraciones | Flyway |
| Documentación | springdoc-openapi 3.1.0 (Swagger UI) |
| Tests | JUnit 5, Mockito, Testcontainers |
| Contenedor | Dockerfile multi-etapa |
| CI | GitHub Actions |
| Despliegue | Google Cloud Run + Neon |

No agregar dependencias fuera de esta lista sin justificarlo. Cada dependencia extra es una
pregunta más que hay que saber responder en la entrevista.

**Boot 4, no Boot 3.** Spring Boot 4.1 corre sobre Spring Framework 7, Jakarta EE 11 e
Hibernate 7. La mayoría de tutoriales, respuestas de StackOverflow y conocimiento entrenado
siguen anclados en 3.x. **No asumir APIs de Boot 3**: consultar `springdoc.org/v4` para la
documentación (la línea 3.x de springdoc es la de Boot 4; la 2.x es para Boot 3) y verificar
contra la documentación oficial de Boot 4 antes de dar por válida cualquier API.

---

## Arquitectura

Hexagonal. La regla es una sola: **las dependencias apuntan hacia adentro.** El paquete `domain`
no importa nada de Spring, de JPA ni de `jakarta.persistence`.

```
com.hoopsleague
├── domain
│   ├── equipo         Equipo (raíz), Jugador (entidad), Dorsal, Posicion, EquipoRepository (puerto)
│   ├── partido        Partido (raíz), Marcador, EstadoPartido, PartidoRepository (puerto)
│   └── shared         Excepciones base de dominio
├── application
│   ├── roster         RosterService
│   ├── partido        PartidoService
│   └── tabla          TablaPosicionesQuery
└── infrastructure
    ├── rest           Controllers, DTOs, ManejadorGlobalErrores
    └── persistence    Entidades JPA, adaptadores de repositorio, mappers
```

Los puertos (`EquipoRepository`, `PartidoRepository`) son interfaces **definidas en `domain`** e
implementadas en `infrastructure.persistence`. El dominio no sabe que existe JPA.

Esta estructura está documentada en `docs/c4/workspace.dsl`. **Si el código se desvía, actualiza el
DSL en el mismo commit.** Un diagrama que no coincide con el repo es peor que no tener diagrama.

---

## Convención de nombres

El dominio usa **español** (lenguaje ubicuo del negocio): `Equipo`, `Jugador`, `Dorsal`, `Marcador`,
`registrarResultado()`. Los sufijos técnicos usan **inglés**: `Controller`, `Service`, `Repository`,
`Adapter`, `Mapper`.

Es una convención mixta deliberada y hay que ser estricto con ella. Nunca `TeamService` junto a
`EquipoController`.

Las rutas de la API y los campos JSON van en español, igual que el dominio.

---

## Reglas de negocio

La columna "dónde" no es negociable: define qué protege el agregado por sí mismo y qué requiere
coordinación en la capa de aplicación.

| # | Regla | Dónde |
|---|---|---|
| RN-01 | Un equipo no puede jugar contra sí mismo | Agregado `Partido` |
| RN-02 | Un equipo no puede tener dos partidos la misma fecha | `PartidoService` |
| RN-03 | Dorsal entre 0 y 99, único entre activos del equipo | Agregado `Equipo` |
| RN-04 | Máximo 12 jugadores activos por roster | Agregado `Equipo` |
| RN-05 | Programar exige ≥ 5 activos en ambos equipos | `PartidoService` |
| RN-06 | No se programa en fecha pasada | Agregado `Partido` |
| RN-07 | Un partido `FINALIZADO` no admite empate | VO `Marcador` |
| RN-08 | El marcador solo se registra desde `EN_CURSO` | Máquina de estados |
| RN-09 | La baja libera el dorsal | Agregado `Equipo` |
| RN-10 | Tabla: victoria 2 pts, derrota 1 pt, no finalizados no puntúan | `TablaPosicionesQuery` |
| RN-11 | Un documento no puede estar activo en dos equipos | `RosterService` |
| RN-12 | Puntos del marcador no negativos | VO `Marcador` |

**RN-05 y RN-11 viven fuera del agregado a propósito**: necesitan consultar información que no
pertenece al agregado que se está modificando. Un agregado nunca recibe un repositorio.

`Partido` referencia a los equipos **por identificador**, nunca por objeto. Un agregado, una transacción.

---

## Máquina de estados de Partido

```
PROGRAMADO ──iniciar()──────────────> EN_CURSO ──registrarResultado()──> FINALIZADO
     │
     └──────suspender(motivo)────────> SUSPENDIDO
```

`FINALIZADO` y `SUSPENDIDO` son terminales. Cualquier transición no listada lanza excepción de dominio.

---

## Endpoints

```
POST   /api/v1/equipos
GET    /api/v1/equipos
GET    /api/v1/equipos/{equipoId}
POST   /api/v1/equipos/{equipoId}/jugadores
GET    /api/v1/equipos/{equipoId}/jugadores
GET    /api/v1/equipos/{equipoId}/jugadores/{jugadorId}
PUT    /api/v1/equipos/{equipoId}/jugadores/{jugadorId}
DELETE /api/v1/equipos/{equipoId}/jugadores/{jugadorId}   (baja lógica)
POST   /api/v1/partidos
GET    /api/v1/partidos
POST   /api/v1/partidos/{partidoId}/inicio
POST   /api/v1/partidos/{partidoId}/resultado
GET    /api/v1/tabla-posiciones
```

Los jugadores cuelgan del equipo porque no existen fuera de él: la ruta refleja el límite del agregado.
Las transiciones de partido son recursos de acción, no un `PATCH` de estado.

---

## Errores

Todas las respuestas de error en `application/problem+json` (RFC 7807), vía un único
`@RestControllerAdvice`. Nunca devolver stacktraces ni mensajes crudos de Spring.

Criterio: **409** cuando el estado actual del recurso impide la operación; **422** cuando los datos
son válidos sintácticamente pero violan una regla de negocio; **400** para fallas de formato.

| Código | Regla | HTTP |
|---|---|---|
| `dorsal-ocupado` | RN-03 (unicidad entre activos) | 409 |
| `roster-completo` | RN-04 | 409 |
| `documento-ya-activo` | RN-11 | 409 |
| `conflicto-de-agenda` | RN-02 | 409 |
| `transicion-no-permitida` | RN-08 | 409 |
| `roster-insuficiente` | RN-05 | 422 |
| `equipos-identicos` | RN-01 | 422 |
| `fecha-en-el-pasado` | RN-06 | 422 |
| `marcador-empatado` | RN-07 | 422 |
| `nombre-equipo-duplicado` | — | 409 |
| `datos-invalidos` | RN-03 (rango del dorsal), formato | 400 |
| `*-no-encontrado` | — | 404 |

---

## Base de datos

Migraciones Flyway versionadas, nunca `ddl-auto: update`. La base respalda las invariantes:

- `UNIQUE (equipo_id, dorsal) WHERE activo = true` — índice parcial, respalda RN-03
- `UNIQUE (documento) WHERE activo = true` — respalda RN-11
- `CHECK (equipo_local_id <> equipo_visitante_id)` — respalda RN-01
- `CHECK (dorsal BETWEEN 0 AND 99)` — respalda RN-03

Las reglas viven en el dominio; la base las respalda. Si alguna vez discrepan, el bug está en el
dominio y la base lo delata en vez de corromper los datos.

---

## Tests

- **Dominio**: unitarios, sin Spring, sin base de datos. Cada invariante (RN-01 a RN-12) necesita al
  menos un test que compruebe que **se rechaza** la violación. Estos son los tests que hay que poder
  mostrar en la entrevista.
- **Aplicación**: unitarios con repositorios mockeados. Cubrir RN-02, RN-05 y RN-11.
- **Integración**: Testcontainers con PostgreSQL real. Cubrir el CRUD de jugadores de punta a punta
  y verificar que los índices parciales funcionan.

No perseguir cobertura alta por sí misma. Cobertura de invariantes, no de líneas.

---

## Commits

Conventional Commits, en inglés, uno por cambio lógico.

```
feat(domain): add Equipo aggregate with roster invariants
test(domain): cover dorsal uniqueness and roster capacity rules
fix(api): return 409 instead of 500 on duplicate dorsal
```

Reglas duras:
- **Cada commit debe compilar y pasar los tests.**
- Los tests van en el mismo commit que la funcionalidad, o en el inmediato siguiente. Nunca todos al final.
- Prohibidos los mensajes tipo `fixes`, `wip`, `final version`, `cambios`.

---

## Notas para la Fase 4 (infraestructura)

La infraestructura va en tres sub-fases, cada una con su revisión: **4a persistencia**,
**4b aplicación**, **4c REST**. No hacerla de un solo golpe: el objetivo del proyecto es poder
defender cada línea, no acumular código correcto imposible de revisar.

Decisiones del dominio (Fases 2–3) que la Fase 4 debe respetar para no romper la encapsulación:

- **Identidad: creación genera, reconstitución recibe.** `Equipo.crear(nombre)` y
  `Partido.programar(...)` generan el UUID. La segunda puerta de entrada, `reconstituir(...)` (4a),
  recibe la identidad y el estado ya persistido y **no revalida** (los datos vienen de la base,
  donde se validaron al escribirse). Constructores privados: son las únicas dos puertas. Evita que
  aparezca un setter de emergencia para cargar un agregado existente.

- **(4a) Round-trip con roster mixto.** El mapper debe preservar los jugadores dados de baja en la
  ida *y* en la vuelta. Si filtra por activos en algún punto, se pierde historial en silencio y
  ningún test unitario lo detecta. Por eso el test de integración de 4a hace ida y vuelta de un
  `Equipo` con roster **mixto** (activos + bajas) y verifica que vuelve idéntico.

- **(4a) RN-03 bajo concurrencia.** La verificación en memoria es optimista: dos altas simultáneas
  con el mismo dorsal la pasan las dos y una revienta contra el índice parcial de Postgres. El
  adaptador debe capturar esa violación de constraint y relanzarla como `DorsalOcupadoException`
  (→ 409); si no, el usuario recibe un 500. La base es la que realmente serializa; el índice parcial
  no es decorativo. Lo mismo aplica a RN-11 (`documento-ya-activo`) y al nombre de equipo duplicado.

- **(4b) RN-11 se consulta global e incluye el propio equipo.** "Un documento no puede estar activo
  en dos equipos" no basta si la consulta mira solo *los otros* equipos: el mismo documento entraría
  dos veces en el mismo equipo con dorsales distintos, y solo lo atraparía el índice único como un
  500 en vez del `documento-ya-activo` (409). `RosterService` consulta toda la liga, el equipo
  destino incluido.

- **(4b/4c) `cambiarDorsal` va en `Equipo`, nunca como setter en `Jugador`.** Cuando llegue la
  actualización de jugador (HU-05, `PUT`), la reasignación de dorsal es una operación de la raíz:
  la unicidad entre activos (RN-03) es una invariante del agregado y solo la raíz puede verla.
  Asignar el dorsal que el jugador **ya tenía** se acepta (no colisiona consigo mismo).

- **RN-03 tiene dos dueños y dos códigos.** El rango (0–99) lo garantiza el VO `Dorsal` al
  construirse → `datos-invalidos` (400). La unicidad entre activos la garantiza el agregado
  `Equipo` → `dorsal-ocupado` (409). Es la misma regla del negocio con dos fronteras distintas.

---

## Fuera de alcance

No implementar, aunque parezca natural:

- Autenticación y autorización
- Estadísticas individuales por partido
- Múltiples temporadas
- Frontend
- Corrección de resultados ya registrados
- Eventos de dominio, CQRS con event sourcing, o cualquier patrón sin una necesidad concreta detrás

Estas exclusiones son decisiones documentadas, no omisiones. Si algo de esto parece necesario,
preguntá antes de implementarlo.

---

## Verificación

```bash
mvn clean verify          # compila y corre todos los tests
docker compose up -d db   # PostgreSQL local para desarrollo
mvn spring-boot:run       # arranca la API en localhost:8080
```

Swagger UI en `http://localhost:8080/swagger-ui.html`.
