DELETE FROM turno;
DELETE FROM ventanilla_tramite;
DELETE FROM ventanilla;
DELETE FROM cajero;
DELETE FROM tramite;
DELETE FROM usuario;

INSERT INTO tramite (codigo, nombre, prefijo, minutos_estimados, orden) VALUES
    ('DEP', 'Depósitos y extracciones', 'D',  4, 1),
    ('PAG', 'Pagos de servicios',       'P',  5, 2),
    ('TAR', 'Tarjetas magnéticas',      'T',  8, 3),
    ('CRE', 'Créditos',                 'C', 15, 4);

INSERT INTO usuario (nombre_usuario, nombre, rol, hash_contrasena) VALUES
    ('recepcion', 'Elena Ruiz',   'RECEPCIONISTA', encode(sha256(convert_to('1234', 'UTF8')), 'hex')),
    ('cajero',    'María Gómez',  'CAJERO',        encode(sha256(convert_to('1234', 'UTF8')), 'hex')),
    ('gerente',   'Jorge Castro', 'GERENTE',       encode(sha256(convert_to('1234', 'UTF8')), 'hex'));

INSERT INTO cajero (codigo, nombre) VALUES
    ('CJ01', 'Ana Martínez'),
    ('CJ02', 'Luis Pérez'),
    ('CJ03', 'María Gómez'),
    ('CJ04', 'Carlos Díaz'),
    ('CJ05', 'Rosa Fernández');

INSERT INTO ventanilla (numero, codigo_cajero, abierta) VALUES
    (1, 'CJ01', TRUE),
    (2, 'CJ02', TRUE),
    (3, 'CJ03', TRUE),
    (4, 'CJ04', TRUE),
    (5, 'CJ05', FALSE);

INSERT INTO ventanilla_tramite (numero_ventanilla, codigo_tramite) VALUES
    (1, 'DEP'),
    (2, 'DEP'), (2, 'PAG'),
    (3, 'PAG'), (3, 'TAR'),
    (4, 'CRE'),
    (5, 'TAR');

INSERT INTO turno (fecha, codigo_tramite, numero, hora_emision, hora_llamada, hora_fin,
                   numero_ventanilla, estado, llamadas) VALUES
    (CURRENT_DATE - 1, 'DEP', 1, '09:00', '09:06', '09:10', 1, 'ATENDIDO', 1),
    (CURRENT_DATE - 1, 'DEP', 2, '09:10', '09:20', '09:25', 2, 'ATENDIDO', 1),
    (CURRENT_DATE - 1, 'DEP', 3, '09:30', '09:33', '09:37', 1, 'ATENDIDO', 1),
    (CURRENT_DATE - 1, 'PAG', 1, '09:05', '09:15', '09:20', 2, 'ATENDIDO', 1),
    (CURRENT_DATE - 1, 'PAG', 2, '09:20', '09:32', '09:38', 3, 'ATENDIDO', 1),
    (CURRENT_DATE - 1, 'PAG', 3, '09:40', '09:47', NULL,    3, 'NO_SE_PRESENTO', 2),
    (CURRENT_DATE - 1, 'TAR', 1, '09:10', '09:25', '09:33', 3, 'ATENDIDO', 1),
    (CURRENT_DATE - 1, 'TAR', 2, '10:00', '10:12', '10:21', 3, 'ATENDIDO', 1),
    (CURRENT_DATE - 1, 'CRE', 1, '09:00', '09:20', '09:35', 4, 'ATENDIDO', 1),
    (CURRENT_DATE - 1, 'CRE', 2, '09:45', '10:05', '10:22', 4, 'ATENDIDO', 1);

INSERT INTO turno (codigo_tramite, numero, hora_emision, hora_llamada, hora_fin,
                   numero_ventanilla, estado, llamadas) VALUES
    ('PAG', 12, LOCALTIME(0) - INTERVAL '50 minutes', LOCALTIME(0) - INTERVAL '41 minutes',
                LOCALTIME(0) - INTERVAL '36 minutes', 2, 'ATENDIDO', 1),
    ('PAG', 13, LOCALTIME(0) - INTERVAL '40 minutes', LOCALTIME(0) - INTERVAL '30 minutes',
                NULL, 2, 'NO_SE_PRESENTO', 2),
    ('TAR',  4, LOCALTIME(0) - INTERVAL '35 minutes', LOCALTIME(0) - INTERVAL '25 minutes',
                LOCALTIME(0) - INTERVAL '15 minutes', 3, 'ATENDIDO', 1),
    ('DEP', 10, LOCALTIME(0) - INTERVAL '20 minutes', LOCALTIME(0) - INTERVAL '14 minutes',
                LOCALTIME(0) - INTERVAL '10 minutes', 1, 'ATENDIDO', 1),
    ('CRE',  2, LOCALTIME(0) - INTERVAL '70 minutes', LOCALTIME(0) - INTERVAL '50 minutes',
                LOCALTIME(0) - INTERVAL '35 minutes', 4, 'ATENDIDO', 1);

INSERT INTO turno (codigo_tramite, numero, hora_emision, hora_llamada, numero_ventanilla, estado, llamadas) VALUES
    ('DEP', 11, LOCALTIME(0) - INTERVAL '12 minutes', LOCALTIME(0) - INTERVAL '3 minutes',  1, 'EN_ATENCION', 1),
    ('CRE',  3, LOCALTIME(0) - INTERVAL '30 minutes', LOCALTIME(0) - INTERVAL '10 minutes', 4, 'EN_ATENCION', 1);

INSERT INTO turno (codigo_tramite, numero, hora_emision) VALUES
    ('PAG', 14, LOCALTIME(0) - INTERVAL '22 minutes'),
    ('PAG', 15, LOCALTIME(0) - INTERVAL '18 minutes'),
    ('PAG', 16, LOCALTIME(0) - INTERVAL '15 minutes'),
    ('PAG', 17, LOCALTIME(0) - INTERVAL '11 minutes'),
    ('PAG', 18, LOCALTIME(0) - INTERVAL '6 minutes'),
    ('PAG', 19, LOCALTIME(0) - INTERVAL '2 minutes'),
    ('TAR',  5, LOCALTIME(0) - INTERVAL '9 minutes'),
    ('TAR',  6, LOCALTIME(0) - INTERVAL '4 minutes'),
    ('DEP', 12, LOCALTIME(0) - INTERVAL '7 minutes'),
    ('DEP', 13, LOCALTIME(0) - INTERVAL '1 minute');
