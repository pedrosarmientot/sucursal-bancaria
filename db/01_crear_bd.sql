DROP TABLE IF EXISTS turno, ventanilla_tramite, ventanilla, cajero, tramite, usuario CASCADE;

CREATE TABLE tramite (
    codigo             VARCHAR(3)  PRIMARY KEY,
    nombre             VARCHAR(60) NOT NULL UNIQUE,
    prefijo            CHAR(1)     NOT NULL UNIQUE CHECK (prefijo IN ('D', 'P', 'T', 'C')),
    minutos_estimados  INTEGER     NOT NULL CHECK (minutos_estimados > 0),
    orden              INTEGER     NOT NULL
);

CREATE TABLE cajero (
    codigo  VARCHAR(10) PRIMARY KEY,
    nombre  VARCHAR(80) NOT NULL
);

CREATE TABLE ventanilla (
    numero         INTEGER     PRIMARY KEY CHECK (numero BETWEEN 1 AND 5),
    codigo_cajero  VARCHAR(10) UNIQUE REFERENCES cajero (codigo),
    abierta        BOOLEAN     NOT NULL DEFAULT FALSE,
    CHECK (abierta = FALSE OR codigo_cajero IS NOT NULL)
);

CREATE TABLE ventanilla_tramite (
    numero_ventanilla  INTEGER    REFERENCES ventanilla (numero),
    codigo_tramite     VARCHAR(3) REFERENCES tramite (codigo),
    PRIMARY KEY (numero_ventanilla, codigo_tramite)
);

CREATE TABLE turno (
    id                 SERIAL      PRIMARY KEY,
    fecha              DATE        NOT NULL DEFAULT CURRENT_DATE,
    codigo_tramite     VARCHAR(3)  NOT NULL REFERENCES tramite (codigo),
    numero             INTEGER     NOT NULL CHECK (numero BETWEEN 1 AND 999),
    hora_emision       TIME        NOT NULL,
    hora_llamada       TIME,
    hora_fin           TIME,
    numero_ventanilla  INTEGER     REFERENCES ventanilla (numero),
    estado             VARCHAR(15) NOT NULL DEFAULT 'EN_ESPERA'
                       CHECK (estado IN ('EN_ESPERA', 'EN_ATENCION', 'ATENDIDO', 'NO_SE_PRESENTO')),
    llamadas           INTEGER     NOT NULL DEFAULT 0 CHECK (llamadas BETWEEN 0 AND 2),

    UNIQUE (fecha, codigo_tramite, numero),
    CHECK (hora_llamada IS NULL OR hora_llamada >= hora_emision),
    CHECK (hora_fin IS NULL OR hora_fin >= hora_llamada),
    CHECK (estado = 'EN_ESPERA' OR numero_ventanilla IS NOT NULL),
    CHECK (estado <> 'NO_SE_PRESENTO' OR llamadas = 2)
);

CREATE UNIQUE INDEX un_cliente_por_ventanilla
    ON turno (fecha, numero_ventanilla)
    WHERE estado = 'EN_ATENCION';

CREATE TABLE usuario (
    nombre_usuario   VARCHAR(20) PRIMARY KEY,
    nombre           VARCHAR(80) NOT NULL,
    rol              VARCHAR(13) NOT NULL CHECK (rol IN ('RECEPCIONISTA', 'CAJERO', 'GERENTE')),
    hash_contrasena  CHAR(64)    NOT NULL
);
