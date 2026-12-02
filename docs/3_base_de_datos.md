# 3. Diseño de la base de datos

Scripts, en orden de ejecución:

1. [`db/01_crear_bd.sql`](../db/01_crear_bd.sql): creación de las tablas y restricciones.
2. [`db/02_datos_prueba.sql`](../db/02_datos_prueba.sql): datos de prueba.
3. [`db/03_consultas.sql`](../db/03_consultas.sql): consultas.

## Diagrama entidad-relación

![Diagrama entidad-relación](diagramas/4_entidad_relacion.png)

Notación de Chen: las entidades se representan con rectángulos, los atributos con elipses (PK indica la clave) y las relaciones con rombos.

- Un trámite clasifica muchos turnos; cada turno pertenece a un trámite.
- Una ventanilla llama y atiende muchos turnos; un turno en espera aún no tiene ventanilla.
- Un cajero trabaja como máximo en una ventanilla.
- La relación entre ventanilla y trámite es de muchos a muchos y se resuelve con la tabla `ventanilla_tramite`.

## Modelo de datos físico

![Modelo de datos físico](diagramas/5_modelo_fisico.png)

El código del turno (por ejemplo, P-014) no se almacena, ya que se obtiene del prefijo del trámite y del número. De esta forma el modelo se mantiene en tercera forma normal.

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

Incluye además turnos atendidos del día actual y del anterior para el cálculo de los promedios.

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
