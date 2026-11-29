# 3. Diseño de la base de datos

Scripts (ejecutar en este orden):
1. [`db/01_crear_bd.sql`](../db/01_crear_bd.sql): creación de las tablas.
2. [`db/02_datos_prueba.sql`](../db/02_datos_prueba.sql): datos del ejemplo.
3. [`db/03_consultas.sql`](../db/03_consultas.sql): consultas.

## Diagrama entidad-relación

```mermaid
erDiagram
    TRAMITE ||--o{ TURNO : "clasifica"
    VENTANILLA |o--o{ TURNO : "atiende"
    CAJERO |o--o| VENTANILLA : "trabaja en"
    VENTANILLA }o--o{ TRAMITE : "atiende (ventanilla_tramite)"

    TRAMITE {
        string codigo PK
        string nombre
        string prefijo
        int minutos_estimados
    }
    CAJERO {
        string codigo PK
        string nombre
    }
    VENTANILLA {
        int numero PK
        boolean abierta
    }
    TURNO {
        int id PK
        date fecha
        int numero
        time hora_emision
        time hora_llamada
        time hora_fin
        string estado
        int llamadas
    }
```

- Un trámite tiene muchos turnos; cada turno es de un solo trámite.
- Una ventanilla atiende muchos turnos a lo largo del día. Un turno en espera todavía no tiene ventanilla.
- Un cajero trabaja como máximo en una ventanilla.
- Una ventanilla atiende uno o varios trámites, y un trámite puede atenderse en varias ventanillas. Es una relación muchos a muchos y se resuelve con la tabla `ventanilla_tramite`.

## Modelo de datos físico (PostgreSQL)

```mermaid
erDiagram
    tramite ||--o{ turno : "fk codigo_tramite"
    tramite ||--o{ ventanilla_tramite : "fk codigo_tramite"
    ventanilla ||--o{ ventanilla_tramite : "fk numero_ventanilla"
    ventanilla |o--o{ turno : "fk numero_ventanilla"
    cajero |o--o| ventanilla : "fk codigo_cajero"

    tramite {
        VARCHAR(3) codigo PK
        VARCHAR(60) nombre UK "NOT NULL"
        CHAR(1) prefijo UK "CHECK D, P, T, C"
        INTEGER minutos_estimados "CHECK > 0"
        INTEGER orden "NOT NULL"
    }
    cajero {
        VARCHAR(10) codigo PK
        VARCHAR(80) nombre "NOT NULL"
    }
    ventanilla {
        INTEGER numero PK "CHECK 1..5"
        VARCHAR(10) codigo_cajero FK,UK
        BOOLEAN abierta "NOT NULL"
    }
    ventanilla_tramite {
        INTEGER numero_ventanilla PK,FK
        VARCHAR(3) codigo_tramite PK,FK
    }
    turno {
        SERIAL id PK
        DATE fecha "NOT NULL"
        VARCHAR(3) codigo_tramite FK "NOT NULL"
        INTEGER numero "CHECK 1..999"
        TIME hora_emision "NOT NULL"
        TIME hora_llamada
        TIME hora_fin
        INTEGER numero_ventanilla FK
        VARCHAR(15) estado "CHECK"
        INTEGER llamadas "CHECK 0..2"
    }
```

El código del turno (por ejemplo P-014) **no se guarda**: se forma con el prefijo del trámite y el número. Así no se repite información (tercera forma normal).

## Reglas del negocio en la base de datos

| Regla | Cómo se asegura en `01_crear_bd.sql` |
|---|---|
| Solo hay 4 prefijos: D, P, T y C | `CHECK (prefijo IN ('D','P','T','C'))` y `UNIQUE` |
| La sucursal tiene 5 ventanillas | `CHECK (numero BETWEEN 1 AND 5)` |
| Un cajero está en una sola ventanilla | `UNIQUE (codigo_cajero)` |
| Una ventanilla abierta tiene cajero | `CHECK (abierta = FALSE OR codigo_cajero IS NOT NULL)` |
| Los turnos van del 001 al 999 y no se repiten en el día | `CHECK (numero BETWEEN 1 AND 999)` y `UNIQUE (fecha, codigo_tramite, numero)` |
| Solo existen 4 estados | `CHECK (estado IN (...))` |
| Las horas van en orden | `CHECK (hora_llamada >= hora_emision)` y `CHECK (hora_fin >= hora_llamada)` |
| Máximo dos llamadas; «no se presentó» solo tras dos | `CHECK (llamadas BETWEEN 0 AND 2)` y `CHECK (estado <> 'NO_SE_PRESENTO' OR llamadas = 2)` |
| **Una ventanilla atiende a un solo cliente a la vez** | índice único `un_cliente_por_ventanilla` sobre `(fecha, numero_ventanilla)` para los turnos `EN_ATENCION` |

Otras dos reglas las controla el programa (`GestorTurnos` y `Turno`):
- un turno «no se presentó» no puede reactivarse;
- una ventanilla abierta debe tener al menos un trámite.

## Datos de prueba

`02_datos_prueba.sql` crea el ejemplo del enunciado con la fecha y la hora actuales:

| Cola | Turnos en espera | Frente |
|---|---|---|
| Pagos | P-014 a P-019 (6 personas) | P-014, 22 minutos esperando |
| Tarjetas | T-005 y T-006 (2 personas) | T-005, 9 minutos esperando |
| Depósitos | D-012 y D-013 | D-012, 7 minutos |
| Créditos | vacía | — |

Configuración de las ventanillas:

| Ventanilla | Cajero | Trámites | Situación |
|---|---|---|---|
| 1 | Ana | Depósitos | atendiendo a D-011 |
| 2 | Luis | Depósitos y pagos | libre |
| **3** | **María** | **Pagos y tarjetas** | **libre** |
| 4 | Carlos | Créditos | atendiendo a C-003 |
| 5 | Rosa | Tarjetas | cerrada |

También hay turnos ya atendidos de hoy y de ayer, para que el reporte de promedios tenga datos.

## Consultas (`03_consultas.sql`)

| Consulta | Qué responde | Resultado con los datos de prueba |
|---|---|---|
| C1 | Tiempo promedio de espera y de atención por trámite (últimos 7 días) | Una fila por trámite |
| C2 | Personas en cada cola y tiempo estimado de espera | Pagos: 6 personas, 15 min. Tarjetas: 2 personas, 16 min. |
| C3 | Contenido de las colas en orden de llegada | P-014 … P-019, T-005, T-006, D-012, D-013 |
| C4 | Siguiente turno que debe llamar la ventanilla 3 | **P-014** (22 min) |
| C5 | Último turno llamado (pantalla de sala) | D-011, ventanilla 1 |
| C6 | Atendidos y no presentados hoy por ventanilla y cajero | Una fila por ventanilla |

Los tres scripts se probaron en orden sobre PostgreSQL 14: se ejecutan sin errores y dan los resultados de esta tabla.
