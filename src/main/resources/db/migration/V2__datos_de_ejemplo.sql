-- Datos de ejemplo para la demo: 4 equipos con rosters completos (12 activos cada uno)
-- y una tanda de partidos finalizados, para que la tabla de posiciones tenga contenido
-- al abrir la app. Todo respeta las invariantes que la base ya vigila (RN-01, RN-03,
-- RN-07, RN-11, RN-12).
--
-- Los equipos usan UUID fijos para poder referenciarlos desde jugadores y partidos.
-- Jugadores y partidos generan su id con gen_random_uuid() (core de PostgreSQL 13+).

-- ---------- Equipos ----------
INSERT INTO equipos (id, nombre, ciudad) VALUES
    ('11111111-1111-1111-1111-111111111111', 'Halcones de Palermo',        'Buenos Aires'),
    ('22222222-2222-2222-2222-222222222222', 'Condores de Mendoza',        'Mendoza'),
    ('33333333-3333-3333-3333-333333333333', 'Tiburones de Mar del Plata', 'Mar del Plata'),
    ('44444444-4444-4444-4444-444444444444', 'Lobos de Cordoba',           'Cordoba');

-- ---------- Rosters (12 activos por equipo) ----------
-- Halcones de Palermo
INSERT INTO jugadores (id, equipo_id, nombre, apellido, documento, dorsal, posicion, altura_cm, activo) VALUES
    (gen_random_uuid(), '11111111-1111-1111-1111-111111111111', 'Mateo',    'Rios',      '40100001',  4, 'BASE',      185, TRUE),
    (gen_random_uuid(), '11111111-1111-1111-1111-111111111111', 'Bruno',    'Alvarez',   '40100002',  5, 'BASE',      188, TRUE),
    (gen_random_uuid(), '11111111-1111-1111-1111-111111111111', 'Tomas',    'Ferrero',   '40100003',  7, 'ESCOLTA',   193, TRUE),
    (gen_random_uuid(), '11111111-1111-1111-1111-111111111111', 'Lucas',    'Molina',    '40100004',  9, 'ESCOLTA',   195, TRUE),
    (gen_random_uuid(), '11111111-1111-1111-1111-111111111111', 'Ivan',     'Sosa',      '40100005', 10, 'ALERO',     200, TRUE),
    (gen_random_uuid(), '11111111-1111-1111-1111-111111111111', 'Nahuel',   'Cabrera',   '40100006', 11, 'ALERO',     201, TRUE),
    (gen_random_uuid(), '11111111-1111-1111-1111-111111111111', 'Gaston',   'Herrera',   '40100007', 13, 'ALA_PIVOT', 205, TRUE),
    (gen_random_uuid(), '11111111-1111-1111-1111-111111111111', 'Diego',    'Paz',       '40100008', 14, 'ALA_PIVOT', 206, TRUE),
    (gen_random_uuid(), '11111111-1111-1111-1111-111111111111', 'Facundo',  'Duarte',    '40100009', 15, 'PIVOT',     210, TRUE),
    (gen_random_uuid(), '11111111-1111-1111-1111-111111111111', 'Emiliano', 'Vega',      '40100010', 21, 'PIVOT',     212, TRUE),
    (gen_random_uuid(), '11111111-1111-1111-1111-111111111111', 'Santiago', 'Nunez',     '40100011', 23, 'BASE',      186, TRUE),
    (gen_random_uuid(), '11111111-1111-1111-1111-111111111111', 'Julian',   'Castro',    '40100012', 24, 'ALERO',     198, TRUE);

-- Condores de Mendoza
INSERT INTO jugadores (id, equipo_id, nombre, apellido, documento, dorsal, posicion, altura_cm, activo) VALUES
    (gen_random_uuid(), '22222222-2222-2222-2222-222222222222', 'Franco',   'Ibarra',    '40200001',  3, 'BASE',      183, TRUE),
    (gen_random_uuid(), '22222222-2222-2222-2222-222222222222', 'Agustin',  'Ledesma',   '40200002',  6, 'BASE',      187, TRUE),
    (gen_random_uuid(), '22222222-2222-2222-2222-222222222222', 'Marcos',   'Ojeda',     '40200003',  8, 'ESCOLTA',   192, TRUE),
    (gen_random_uuid(), '22222222-2222-2222-2222-222222222222', 'Ramiro',   'Peralta',   '40200004',  9, 'ESCOLTA',   194, TRUE),
    (gen_random_uuid(), '22222222-2222-2222-2222-222222222222', 'Ezequiel', 'Aguirre',   '40200005', 12, 'ALERO',     199, TRUE),
    (gen_random_uuid(), '22222222-2222-2222-2222-222222222222', 'Lautaro',  'Correa',    '40200006', 14, 'ALERO',     202, TRUE),
    (gen_random_uuid(), '22222222-2222-2222-2222-222222222222', 'Matias',   'Godoy',     '40200007', 16, 'ALA_PIVOT', 204, TRUE),
    (gen_random_uuid(), '22222222-2222-2222-2222-222222222222', 'Nicolas',  'Ramos',     '40200008', 18, 'ALA_PIVOT', 207, TRUE),
    (gen_random_uuid(), '22222222-2222-2222-2222-222222222222', 'Joaquin',  'Miranda',   '40200009', 20, 'PIVOT',     209, TRUE),
    (gen_random_uuid(), '22222222-2222-2222-2222-222222222222', 'Valentin', 'Rojas',     '40200010', 22, 'PIVOT',     213, TRUE),
    (gen_random_uuid(), '22222222-2222-2222-2222-222222222222', 'Thiago',   'Benitez',   '40200011', 25, 'BASE',      184, TRUE),
    (gen_random_uuid(), '22222222-2222-2222-2222-222222222222', 'Alan',     'Figueroa',  '40200012', 30, 'ALERO',     197, TRUE);

-- Tiburones de Mar del Plata
INSERT INTO jugadores (id, equipo_id, nombre, apellido, documento, dorsal, posicion, altura_cm, activo) VALUES
    (gen_random_uuid(), '33333333-3333-3333-3333-333333333333', 'Simon',    'Acosta',    '40300001',  4, 'BASE',      182, TRUE),
    (gen_random_uuid(), '33333333-3333-3333-3333-333333333333', 'Benjamin', 'Suarez',    '40300002',  5, 'BASE',      186, TRUE),
    (gen_random_uuid(), '33333333-3333-3333-3333-333333333333', 'Ciro',     'Dominguez', '40300003',  7, 'ESCOLTA',   191, TRUE),
    (gen_random_uuid(), '33333333-3333-3333-3333-333333333333', 'Dylan',    'Medina',    '40300004', 10, 'ESCOLTA',   196, TRUE),
    (gen_random_uuid(), '33333333-3333-3333-3333-333333333333', 'Lisandro', 'Cardozo',   '40300005', 11, 'ALERO',     200, TRUE),
    (gen_random_uuid(), '33333333-3333-3333-3333-333333333333', 'Maximo',   'Ponce',     '40300006', 13, 'ALERO',     203, TRUE),
    (gen_random_uuid(), '33333333-3333-3333-3333-333333333333', 'Bautista', 'Silva',     '40300007', 15, 'ALA_PIVOT', 205, TRUE),
    (gen_random_uuid(), '33333333-3333-3333-3333-333333333333', 'Elias',    'Romero',    '40300008', 17, 'ALA_PIVOT', 208, TRUE),
    (gen_random_uuid(), '33333333-3333-3333-3333-333333333333', 'Felipe',   'Gomez',     '40300009', 19, 'PIVOT',     211, TRUE),
    (gen_random_uuid(), '33333333-3333-3333-3333-333333333333', 'Isaac',    'Torres',    '40300010', 21, 'PIVOT',     214, TRUE),
    (gen_random_uuid(), '33333333-3333-3333-3333-333333333333', 'Pedro',    'Luna',      '40300011', 24, 'BASE',      185, TRUE),
    (gen_random_uuid(), '33333333-3333-3333-3333-333333333333', 'Camilo',   'Vera',      '40300012', 28, 'ALERO',     199, TRUE);

-- Lobos de Cordoba
INSERT INTO jugadores (id, equipo_id, nombre, apellido, documento, dorsal, posicion, altura_cm, activo) VALUES
    (gen_random_uuid(), '44444444-4444-4444-4444-444444444444', 'Axel',     'Maldonado', '40400001',  6, 'BASE',      184, TRUE),
    (gen_random_uuid(), '44444444-4444-4444-4444-444444444444', 'Renzo',    'Campos',    '40400002',  8, 'BASE',      188, TRUE),
    (gen_random_uuid(), '44444444-4444-4444-4444-444444444444', 'Gael',     'Ortiz',     '40400003',  9, 'ESCOLTA',   193, TRUE),
    (gen_random_uuid(), '44444444-4444-4444-4444-444444444444', 'Salvador', 'Nieto',     '40400004', 11, 'ESCOLTA',   195, TRUE),
    (gen_random_uuid(), '44444444-4444-4444-4444-444444444444', 'Enzo',     'Cordoba',   '40400005', 12, 'ALERO',     201, TRUE),
    (gen_random_uuid(), '44444444-4444-4444-4444-444444444444', 'Vicente',  'Escobar',   '40400006', 14, 'ALERO',     202, TRUE),
    (gen_random_uuid(), '44444444-4444-4444-4444-444444444444', 'Alonso',   'Reyes',     '40400007', 16, 'ALA_PIVOT', 206, TRUE),
    (gen_random_uuid(), '44444444-4444-4444-4444-444444444444', 'Baltasar', 'Guzman',    '40400008', 18, 'ALA_PIVOT', 207, TRUE),
    (gen_random_uuid(), '44444444-4444-4444-4444-444444444444', 'Tobias',   'Navarro',   '40400009', 20, 'PIVOT',     210, TRUE),
    (gen_random_uuid(), '44444444-4444-4444-4444-444444444444', 'Amaro',    'Salas',     '40400010', 22, 'PIVOT',     215, TRUE),
    (gen_random_uuid(), '44444444-4444-4444-4444-444444444444', 'Cristobal','Mendez',    '40400011', 23, 'BASE',      183, TRUE),
    (gen_random_uuid(), '44444444-4444-4444-4444-444444444444', 'Lorenzo',  'Farias',    '40400012', 27, 'ALERO',     198, TRUE);

-- ---------- Partidos ----------
-- Finalizados: dos vueltas parciales. Ningun marcador empatado (RN-07). victoria 2 / derrota 1 (RN-10).
-- Equipos: A=Halcones, B=Condores, C=Tiburones, D=Lobos.
INSERT INTO partidos (id, equipo_local_id, equipo_visitante_id, fecha, estado, puntos_local, puntos_visitante, motivo_suspension) VALUES
    -- Vuelta 1
    (gen_random_uuid(), '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', '2026-07-05', 'FINALIZADO',  88,  79, NULL), -- A gana a B
    (gen_random_uuid(), '33333333-3333-3333-3333-333333333333', '44444444-4444-4444-4444-444444444444', '2026-07-06', 'FINALIZADO',  72,  95, NULL), -- D gana a C
    (gen_random_uuid(), '11111111-1111-1111-1111-111111111111', '33333333-3333-3333-3333-333333333333', '2026-07-12', 'FINALIZADO', 101,  98, NULL), -- A gana a C
    (gen_random_uuid(), '22222222-2222-2222-2222-222222222222', '44444444-4444-4444-4444-444444444444', '2026-07-13', 'FINALIZADO',  84,  80, NULL), -- B gana a D
    (gen_random_uuid(), '11111111-1111-1111-1111-111111111111', '44444444-4444-4444-4444-444444444444', '2026-07-19', 'FINALIZADO',  77,  90, NULL), -- D gana a A
    (gen_random_uuid(), '22222222-2222-2222-2222-222222222222', '33333333-3333-3333-3333-333333333333', '2026-07-20', 'FINALIZADO',  69,  88, NULL), -- C gana a B
    -- Vuelta 2 (parcial)
    (gen_random_uuid(), '22222222-2222-2222-2222-222222222222', '11111111-1111-1111-1111-111111111111', '2026-08-02', 'FINALIZADO',  82,  91, NULL), -- A gana a B
    (gen_random_uuid(), '44444444-4444-4444-4444-444444444444', '33333333-3333-3333-3333-333333333333', '2026-08-03', 'FINALIZADO', 100,  97, NULL), -- D gana a C
    -- Programado a futuro: no finalizado, no puntua (RN-10). Marcador nulo.
    (gen_random_uuid(), '33333333-3333-3333-3333-333333333333', '11111111-1111-1111-1111-111111111111', '2026-09-15', 'PROGRAMADO', NULL, NULL, NULL);
