## Criterios de aceptación

Esta es la especificación de los tests. **Los tests se derivan de esta lista, no de la
implementación.** Si un criterio no tiene test, la fase no está cerrada. Si el código hace algo
que esta lista no dice, sobra o falta un criterio: preguntar antes de asumir.

### HU-01 · Registrar equipo
- Con un nombre no registrado → se crea el equipo con roster vacío.
- Con un nombre ya existente → se rechaza (`nombre-equipo-duplicado`, 409).
- Con nombre vacío o solo espacios → se rechaza (`datos-invalidos`, 400).

### HU-02 · Consultar equipos
- El listado devuelve nombre, ciudad y cantidad de jugadores activos.
- El resultado es paginado.
- Un equipo inexistente → `equipo-no-encontrado`, 404.

### HU-03 · Registrar jugador en el roster
- Con roster bajo el máximo y dorsal libre → el jugador queda activo.
- Con dorsal ya usado por un **activo** del mismo equipo → `dorsal-ocupado`, 409.
- Con dorsal usado por un jugador **dado de baja** del mismo equipo → se acepta (RN-09).
- Con 12 activos en el roster → `roster-completo`, 409.
- Con dorsal fuera de 0–99 → `datos-invalidos`, 400.
- Con un documento ya activo en **otro** equipo → `documento-ya-activo`, 409.
- Con un documento ya activo en el **mismo** equipo → `documento-ya-activo`, 409.

### HU-04 · Consultar jugadores
- Por defecto solo lista jugadores activos.
- Filtrable por posición y por estado (activo / baja).
- Paginado y ordenable por dorsal o apellido.
- Un jugador inexistente en ese equipo → `jugador-no-encontrado`, 404.

### HU-05 · Actualizar datos de un jugador
- Se pueden modificar nombres, posición, altura y dorsal.
- El documento de identidad **no** es modificable.
- Con un dorsal ocupado por otro activo del mismo equipo → `dorsal-ocupado`, 409.
- Asignar al jugador el dorsal que **ya tenía** → se acepta (no colisiona consigo mismo).

### HU-06 · Dar de baja a un jugador
- La baja es lógica: el jugador deja de estar activo pero sigue siendo consultable.
- El dorsal queda disponible de inmediato.
- Dar de baja a un jugador **ya dado de baja** → no produce error (idempotente).
- Dar de baja a un jugador inexistente → `jugador-no-encontrado`, 404.

### HU-07 · Programar un partido
- Con dos equipos distintos, ambos con ≥ 5 activos, y fecha futura → queda `PROGRAMADO`.
- Con fecha **de hoy** → se acepta (RN-06 prohíbe el pasado, no el presente).
- Con el mismo equipo en ambos lados → `equipos-identicos`, 422.
- Con alguno de los equipos con < 5 activos → `roster-insuficiente`, 422.
- Con alguno de los equipos ya con un partido esa fecha → `conflicto-de-agenda`, 409.
- Con fecha anterior a hoy → `fecha-en-el-pasado`, 422.
- Con un equipo inexistente → `equipo-no-encontrado`, 404.

### HU-08 · Registrar el resultado de un partido
- Sobre un partido `EN_CURSO` con marcador no empatado → pasa a `FINALIZADO`.
- Con marcador empatado → `marcador-empatado`, 422.
- Sobre un partido `PROGRAMADO`, `FINALIZADO` o `SUSPENDIDO` → `transicion-no-permitida`, 409.
- Con algún puntaje negativo → `datos-invalidos`, 400.

### HU-09 · Consultar la tabla de posiciones
- Solo considera partidos `FINALIZADO`.
- Cada fila muestra jugados, ganados, perdidos, puntos a favor, en contra, diferencia y puntos.
- Victoria suma 2 puntos, derrota suma 1.
- Un equipo sin partidos finalizados aparece con todo en cero.
- Orden: puntos, luego diferencia de puntos, luego puntos a favor.

### Transiciones de Partido
- `PROGRAMADO → EN_CURSO` con `iniciar()` → permitida.
- `PROGRAMADO → SUSPENDIDO` con `suspender(motivo)` → permitida; motivo vacío se rechaza.
- `EN_CURSO → FINALIZADO` con `registrarResultado()` → permitida.
- Cualquier transición desde `FINALIZADO` o `SUSPENDIDO` → `transicion-no-permitida`, 409.
- `PROGRAMADO → FINALIZADO` directo → `transicion-no-permitida`, 409.
