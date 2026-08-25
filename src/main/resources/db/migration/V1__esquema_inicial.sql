-- Esquema inicial de Hoops League.
-- La base respalda las invariantes de dominio; el dominio es la fuente de verdad
-- y la base actua como red de seguridad (ver CLAUDE.md).

CREATE TABLE equipos (
    id     UUID         PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    ciudad VARCHAR(100) NOT NULL,
    CONSTRAINT uq_equipos_nombre UNIQUE (nombre)
);

CREATE TABLE jugadores (
    id        UUID         PRIMARY KEY,
    equipo_id UUID         NOT NULL REFERENCES equipos (id),
    nombre    VARCHAR(100) NOT NULL,
    apellido  VARCHAR(100) NOT NULL,
    documento VARCHAR(50)  NOT NULL,
    dorsal    SMALLINT     NOT NULL,
    posicion  VARCHAR(20)  NOT NULL,
    altura_cm SMALLINT,
    activo    BOOLEAN      NOT NULL DEFAULT TRUE,
    -- RN-03: dorsal entre 0 y 99
    CONSTRAINT chk_jugadores_dorsal CHECK (dorsal BETWEEN 0 AND 99),
    -- altura opcional, pero si se registra debe ser plausible
    CONSTRAINT chk_jugadores_altura CHECK (altura_cm IS NULL OR altura_cm BETWEEN 100 AND 260)
);

-- RN-03: dorsal unico entre los jugadores activos de un mismo equipo (indice parcial)
CREATE UNIQUE INDEX uq_jugadores_equipo_dorsal_activo
    ON jugadores (equipo_id, dorsal)
    WHERE activo = TRUE;

-- RN-11: un documento no puede estar activo en dos equipos a la vez (indice parcial)
CREATE UNIQUE INDEX uq_jugadores_documento_activo
    ON jugadores (documento)
    WHERE activo = TRUE;

CREATE INDEX idx_jugadores_equipo ON jugadores (equipo_id);

CREATE TABLE partidos (
    id                  UUID        PRIMARY KEY,
    equipo_local_id     UUID        NOT NULL REFERENCES equipos (id),
    equipo_visitante_id UUID        NOT NULL REFERENCES equipos (id),
    fecha               DATE        NOT NULL,
    estado              VARCHAR(20) NOT NULL,
    puntos_local        INTEGER,
    puntos_visitante    INTEGER,
    motivo_suspension   VARCHAR(255),
    -- RN-01: un equipo no puede jugar contra si mismo
    CONSTRAINT chk_partidos_equipos_distintos
        CHECK (equipo_local_id <> equipo_visitante_id),
    -- RN-12: puntos del marcador no negativos
    CONSTRAINT chk_partidos_puntos_no_negativos
        CHECK (
            (puntos_local IS NULL OR puntos_local >= 0) AND
            (puntos_visitante IS NULL OR puntos_visitante >= 0)
        ),
    -- RN-07: un partido finalizado no puede estar empatado
    -- (en basquet el empate obliga a tiempo extra: es un estado imposible del dominio)
    CONSTRAINT chk_partidos_finalizado_sin_empate
        CHECK (
            estado <> 'FINALIZADO'
            OR (puntos_local IS NOT NULL
                AND puntos_visitante IS NOT NULL
                AND puntos_local <> puntos_visitante)
        )
);

CREATE INDEX idx_partidos_equipo_local ON partidos (equipo_local_id);
CREATE INDEX idx_partidos_equipo_visitante ON partidos (equipo_visitante_id);
