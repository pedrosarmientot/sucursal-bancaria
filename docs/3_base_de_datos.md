# 3. Diseño de la base de datos

Scripts, en orden de ejecución:

1. [`db/01_crear_bd.sql`](../db/01_crear_bd.sql): creación de las tablas y restricciones.
2. [`db/02_datos_prueba.sql`](../db/02_datos_prueba.sql): datos de prueba.
3. [`db/03_consultas.sql`](../db/03_consultas.sql): consultas.

## Diagrama entidad-relación

![Diagrama entidad-relación](diagramas/4_entidad_relacion.png)

Notación:

- Las entidades se representan con rectángulos, las relaciones con rombos y los atributos con elipses.
- Los atributos llave aparecen subrayados.
- El tipo de correspondencia (1 o n/m) se escribe junto a cada entidad.

Entidades y relaciones:

| Relación | Entidades | Tipo | Significado |
|---|---|---|---|
| trabaja en | CAJERO – VENTANILLA | 1 : 1 | Un cajero trabaja en una ventanilla y una ventanilla tiene un cajero. |
| atiende | VENTANILLA – TRAMITE | n : m | Una ventanilla atiende varios trámites y un trámite se atiende en varias ventanillas. |
| llama | VENTANILLA – TURNO | 1 : n | Una ventanilla llama a muchos turnos. Un turno en espera todavía no tiene ventanilla. |
| clasifica | TRAMITE – TURNO | 1 : n | Un trámite clasifica muchos turnos y cada turno pertenece a un trámite. |

- **TURNO es una entidad débil.** Su número (001 a 999) se repite en cada trámite y cada día: P-014 y T-014 tienen el mismo número. Con sus propios atributos no se identifica, por lo que necesita la llave de TRAMITE. Se representa con doble rectángulo y con una saeta en la relación `clasifica`, que es binaria 1 : n y tiene cardinalidad 1 del lado de la entidad regular. Su llave es (codigo del trámite, fecha, numero).
- Los atributos `hora_llamada`, `hora_fin` y `llamadas` pertenecen a la relación `llama`, porque describen la llamada que hace la ventanilla y no existen mientras el turno está en espera.
- USUARIO representa a las personas que inician sesión en el sistema (recepcionista, cajero o gerente, según su `rol`). No participa en ninguna relación del negocio: solo se utiliza para la autenticación.
- Todos los atributos son simples y monovaluados. El código del turno (P-014) no es un atributo, ya que se obtiene del prefijo del trámite y del número.

## Modelo relacional

Las llaves primarias aparecen subrayadas y las llaves extranjeras se indican con →.

- TRAMITE (<ins>codigo</ins>, nombre, prefijo, minutos_estimados, orden)
- CAJERO (<ins>codigo</ins>, nombre)
- VENTANILLA (<ins>numero</ins>, codigo_cajero → CAJERO, abierta)
- VENTANILLA_TRAMITE (<ins>numero_ventanilla</ins> → VENTANILLA, <ins>codigo_tramite</ins> → TRAMITE)
- TURNO (<ins>id</ins>, fecha, codigo_tramite → TRAMITE, numero, hora_emision, hora_llamada, hora_fin, numero_ventanilla → VENTANILLA, estado, llamadas)
- USUARIO (<ins>nombre_usuario</ins>, nombre, rol, hash_contrasena)

Paso del diagrama entidad-relación a tablas:

| Elemento del DER | Resultado |
|---|---|
| Entidades CAJERO, VENTANILLA, TRAMITE y USUARIO | Una tabla por entidad, con su llave como llave primaria. El atributo `contrasena` de USUARIO se guarda como `hash_contrasena`, el resumen SHA-256 de la contraseña. |
| Relación `atiende` (n : m) | Tabla `ventanilla_tramite`. Su llave combina las llaves de las dos entidades. |
| Relación `trabaja en` (1 : 1) | Llave extranjera `codigo_cajero` en `ventanilla`, con `UNIQUE`. Admite nulos porque una ventanilla cerrada puede no tener cajero. |
| Relación `clasifica` (1 : n) | Llave extranjera `codigo_tramite` en `turno`. |
| Relación `llama` (1 : n) | Llave extranjera `numero_ventanilla` en `turno`, junto con los atributos de la relación (`hora_llamada`, `hora_fin`, `llamadas`). |
| Entidad débil TURNO | Tabla `turno`, que incluye la llave de TRAMITE. |

La llave de la entidad débil, (fecha, codigo_tramite, numero), es una llave candidata y se declara con `UNIQUE`. Como llave primaria se escoge `id`, un número simple que asigna PostgreSQL. Así el programa identifica cada turno con un solo valor.

## Normalización

Dependencias funcionales de cada relación:

| Relación | Dependencias funcionales | Llaves candidatas |
|---|---|---|
| TRAMITE | codigo → nombre, prefijo, minutos_estimados, orden<br>nombre → codigo, prefijo, minutos_estimados, orden<br>prefijo → codigo, nombre, minutos_estimados, orden | codigo (primaria), nombre, prefijo |
| CAJERO | codigo → nombre | codigo |
| VENTANILLA | numero → codigo_cajero, abierta<br>codigo_cajero → numero, abierta | numero (primaria), codigo_cajero |
| VENTANILLA_TRAMITE | no hay atributos fuera de la llave | (numero_ventanilla, codigo_tramite) |
| TURNO | id → resto de los atributos<br>fecha, codigo_tramite, numero → resto de los atributos | id (primaria), (fecha, codigo_tramite, numero) |
| USUARIO | nombre_usuario → nombre, rol, hash_contrasena | nombre_usuario |

- **1FN:** todos los valores son atómicos y no hay grupos repetitivos. Los trámites de una ventanilla están en `ventanilla_tramite` y no en una lista dentro de `ventanilla`.
- **2FN:** en VENTANILLA_TRAMITE, la única tabla con llave primaria compuesta, no hay atributos no llave. En TURNO ningún atributo no llave depende solo de una parte de la llave candidata compuesta. Por ejemplo, `minutos_estimados` depende solo de `codigo_tramite`, y por eso está en TRAMITE y no en TURNO.
- **3FN:** no hay dependencias transitivas. TURNO no guarda el prefijo ni el nombre del trámite (codigo_tramite → prefijo), ni el cajero de la ventanilla (numero_ventanilla → codigo_cajero). Esos datos se obtienen con una reunión.
- **FNBC:** en todas las relaciones cada determinante es una llave candidata. Las llaves candidatas de TURNO no se solapan, por lo que en esa tabla la 3FN y la FNBC coinciden.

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
