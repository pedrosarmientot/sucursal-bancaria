# 3. Diseño de la base de datos

Scripts, en orden de ejecución:

1. [`db/01_crear_bd.sql`](../db/01_crear_bd.sql): creación de las tablas y restricciones.
2. [`db/02_datos_prueba.sql`](../db/02_datos_prueba.sql): datos de prueba.
3. [`db/03_consultas.sql`](../db/03_consultas.sql): consultas.

## Diagrama entidad-relación

![Diagrama entidad-relación](diagramas/4_entidad_relacion.png)

Notación: entidades en rectángulos, relaciones en rombos, atributos en elipses y llaves subrayadas.

| Relación | Entidades | Tipo | Significado |
|---|---|---|---|
| trabaja en | CAJERO – VENTANILLA | 1 : 1 | Cada ventanilla tiene un cajero. |
| atiende | VENTANILLA – TRAMITE | n : m | Una ventanilla atiende varios trámites y un trámite se atiende en varias ventanillas. |
| llama | VENTANILLA – TURNO | 1 : n | Una ventanilla llama a muchos turnos. |
| clasifica | TRAMITE – TURNO | 1 : n | Cada turno es de un trámite. |

- TURNO es una entidad débil: su número se repite en cada trámite (P-014 y T-014), por lo que necesita la llave de TRAMITE. Su llave es (codigo del trámite, fecha, numero).
- `hora_llamada`, `hora_fin` y `llamadas` son atributos de la relación `llama`.
- USUARIO guarda las personas que inician sesión y su rol. No se relaciona con las demás entidades.

## Modelo relacional

Llaves primarias subrayadas; las llaves extranjeras se indican con →.

- TRAMITE (<ins>codigo</ins>, nombre, prefijo, minutos_estimados, orden)
- CAJERO (<ins>codigo</ins>, nombre)
- VENTANILLA (<ins>numero</ins>, codigo_cajero → CAJERO, abierta)
- VENTANILLA_TRAMITE (<ins>numero_ventanilla</ins> → VENTANILLA, <ins>codigo_tramite</ins> → TRAMITE)
- TURNO (<ins>id</ins>, fecha, codigo_tramite → TRAMITE, numero, hora_emision, hora_llamada, hora_fin, numero_ventanilla → VENTANILLA, estado, llamadas)
- USUARIO (<ins>nombre_usuario</ins>, nombre, rol, hash_contrasena)

Paso del diagrama a tablas:

- Cada entidad es una tabla.
- La relación n : m `atiende` es la tabla `ventanilla_tramite`.
- Las relaciones 1 : 1 y 1 : n son llaves extranjeras: `codigo_cajero` en `ventanilla`, y `codigo_tramite` y `numero_ventanilla` en `turno`.
- En `turno` se usa `id` como llave primaria por simplicidad, y la combinación (fecha, codigo_tramite, numero) se declara `UNIQUE`.
- La contraseña se guarda como `hash_contrasena`, el resumen SHA-256.

## Normalización

| Tabla | Dependencias funcionales |
|---|---|
| TRAMITE | codigo → nombre, prefijo, minutos_estimados, orden |
| CAJERO | codigo → nombre |
| VENTANILLA | numero → codigo_cajero, abierta |
| VENTANILLA_TRAMITE | solo tiene la llave |
| TURNO | id → resto de los atributos |
| USUARIO | nombre_usuario → nombre, rol, hash_contrasena |

- **1FN:** todos los valores son atómicos. Los trámites de una ventanilla están en `ventanilla_tramite` y no en una lista.
- **2FN:** la única llave compuesta es la de VENTANILLA_TRAMITE, que no tiene otros atributos.
- **3FN:** no hay dependencias transitivas. Por ejemplo, TURNO no guarda el nombre del trámite ni el cajero; se obtienen con una consulta.

## Modelo de datos físico

![Modelo de datos físico](diagramas/5_modelo_fisico.png)

## Restricciones de integridad

| Regla del negocio | Restricción |
|---|---|
| Cuatro prefijos de trámite: D, P, T y C | `CHECK (prefijo IN ('D','P','T','C'))`, `UNIQUE` |
| Cinco ventanillas | `CHECK (numero BETWEEN 1 AND 5)` |
| Un cajero por ventanilla | `UNIQUE (codigo_cajero)` |
| Una ventanilla abierta tiene cajero | `CHECK (abierta = FALSE OR codigo_cajero IS NOT NULL)` |
| Numeración de 001 a 999 por trámite y día | `CHECK (numero BETWEEN 1 AND 999)`, `UNIQUE (fecha, codigo_tramite, numero)` |
| Estados válidos del turno | `CHECK (estado IN (...))` |
| Orden de las horas | `CHECK (hora_llamada >= hora_emision)`, `CHECK (hora_fin >= hora_llamada)` |
| Máximo dos llamadas; no presentado tras dos llamadas | `CHECK (llamadas BETWEEN 0 AND 2)`, `CHECK (estado <> 'NO_SE_PRESENTO' OR llamadas = 2)` |
| Tres roles de usuario | `CHECK (rol IN ('RECEPCIONISTA','CAJERO','GERENTE'))` |
| Una ventanilla atiende a un solo cliente a la vez | índice único `un_cliente_por_ventanilla` sobre `(fecha, numero_ventanilla)` para los turnos en atención |

Las reglas «un turno no presentado no se reactiva» y «una ventanilla abierta tiene al menos un trámite» se controlan en las clases `Turno` y `GestorTurnos`.

## Datos de prueba

El script `02_datos_prueba.sql` reproduce la situación del enunciado en la fecha y hora de su ejecución:

| Cola | Turnos en espera | Frente |
|---|---|---|
| Pagos | P-014 a P-019 (6) | P-014, 22 minutos |
| Tarjetas | T-005 y T-006 (2) | T-005, 9 minutos |
| Depósitos | D-012 y D-013 | D-012, 7 minutos |
| Créditos | ninguno | — |

| Ventanilla | Cajero | Trámites | Estado |
|---|---|---|---|
| 1 | Ana Martínez | Depósitos | atendiendo D-011 |
| 2 | Luis Pérez | Depósitos y pagos | libre |
| 3 | María Gómez | Pagos y tarjetas | libre |
| 4 | Carlos Díaz | Créditos | atendiendo C-003 |
| 5 | Rosa Fernández | Tarjetas | cerrada |

Incluye además turnos atendidos del día actual y del anterior para el cálculo de los promedios, y tres usuarios, uno por rol: `recepcion`, `cajero` y `gerente`, con contraseña `1234`. La contraseña se guarda con `encode(sha256(...), 'hex')`.

## Consultas

| Consulta | Información | Resultado con los datos de prueba |
|---|---|---|
| C1 | Tiempo promedio de espera y de atención por trámite (últimos 7 días) | Una fila por trámite |
| C2 | Personas en cada cola y tiempo estimado de espera | Pagos: 6 personas, 15 min; tarjetas: 2 personas, 16 min |
| C3 | Contenido de las colas en orden de llegada | P-014 a P-019, T-005, T-006, D-012, D-013 |
| C4 | Siguiente turno de la ventanilla 3 | P-014 (22 min) |
| C5 | Último turno llamado | D-011, ventanilla 1 |
| C6 | Turnos atendidos y no presentados por ventanilla y cajero | Una fila por ventanilla |

Los scripts se ejecutaron en orden sobre PostgreSQL 19 sin errores y con los resultados indicados.
