-- =====================================================================
-- Sistema de turnos de la sucursal bancaria
-- Script 1: creación de las tablas (PostgreSQL)
--
-- Antes, crear la base de datos una sola vez:
--   CREATE DATABASE sucursal_bancaria;
-- =====================================================================

DROP TABLE IF EXISTS turno, ventanilla_tramite, ventanilla, cajero, tramite CASCADE;

-- Tipos de trámite: D, P, T y C
CREATE TABLE tramite (
    codigo             VARCHAR(3)  PRIMARY KEY,
    nombre             VARCHAR(60) NOT NULL UNIQUE,
    prefijo            CHAR(1)     NOT NULL UNIQUE CHECK (prefijo IN ('D', 'P', 'T', 'C')),
    minutos_estimados  INTEGER     NOT NULL CHECK (minutos_estimados > 0),
    orden              INTEGER     NOT NULL           -- orden en que se muestran en pantalla
);

CREATE TABLE cajero (
    codigo  VARCHAR(10) PRIMARY KEY,
    nombre  VARCHAR(80) NOT NULL
);

-- Las cinco ventanillas con la configuración del día que fija el gerente
CREATE TABLE ventanilla (
    numero         INTEGER     PRIMARY KEY CHECK (numero BETWEEN 1 AND 5),
    codigo_cajero  VARCHAR(10) UNIQUE REFERENCES cajero (codigo),  -- un cajero en una sola ventanilla
    abierta        BOOLEAN     NOT NULL DEFAULT FALSE,
    CHECK (abierta = FALSE OR codigo_cajero IS NOT NULL)             -- abierta solo con cajero
);

-- Trámites que atiende cada ventanilla (relación muchos a muchos)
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

    -- la numeración 001..999 no se repite para un trámite en el mismo día
    UNIQUE (fecha, codigo_tramite, numero),
    -- las horas van en orden: emisión <= llamada <= fin
    CHECK (hora_llamada IS NULL OR hora_llamada >= hora_emision),
    CHECK (hora_fin IS NULL OR hora_fin >= hora_llamada),
    -- un turno que ya fue llamado tiene ventanilla
    CHECK (estado = 'EN_ESPERA' OR numero_ventanilla IS NOT NULL),
    -- «no se presentó» solo después de dos llamadas
    CHECK (estado <> 'NO_SE_PRESENTO' OR llamadas = 2)
);

-- Una ventanilla atiende a un solo cliente a la vez
CREATE UNIQUE INDEX un_cliente_por_ventanilla
    ON turno (fecha, numero_ventanilla)
    WHERE estado = 'EN_ATENCION';
