# 4. Casos de prueba

Las pruebas se implementan con JUnit 5 y se ejecutan con `mvn test`.

## Caso de uso Llamar al siguiente cliente

Clase de prueba: [`GestorTurnosTest`](../src/test/java/banco/turnos/servicio/GestorTurnosTest.java).

Condiciones iniciales (datos de ejemplo a las 10:00):

- Pagos: P-014 a P-019; P-014 con 22 minutos de espera.
- Tarjetas: T-005 y T-006; T-005 con 9 minutos de espera.
- Ventanilla 3 libre, con pagos y tarjetas.
- Ventanilla 1 atendiendo D-011.
- Ventanilla 5 cerrada.

| Id | Caso | Entrada | Resultado esperado | Resultado obtenido |
|---|---|---|---|---|
| CP-01 | Situación del enunciado | Llamar desde la ventanilla 3 | Se llama a P-014; la cola de pagos pasa de 6 a 5 con P-015 al frente; P-014 queda en la ventanilla 3. | Correcto |
| CP-02 | Llamadas sucesivas | Llamar y finalizar 8 veces en la ventanilla 3 | Orden: P-014, P-015, P-016, P-017, T-005, P-018, T-006, P-019. | Correcto |
| CP-03 | Estructura vacía | Llamar desde la ventanilla 1 sin turnos | Mensaje "No hay clientes esperando para los trámites de la ventanilla 1 (Depósitos y extracciones)." | Correcto |
| CP-04 | Un solo elemento | Emitir D-001 y llamar desde la ventanilla 1 | Se llama a D-001 y la cola queda vacía. | Correcto |
| CP-05 | Ventanilla inexistente | Ventanillas 6 y 0 | Mensaje "La ventanilla 6 no existe. Las ventanillas válidas son de la 1 a la 5." | Correcto |
| CP-06 | Ventanilla cerrada | Ventanilla 5 | Mensaje "La ventanilla 5 está cerrada." | Correcto |
| CP-07 | Ventanilla ocupada | Ventanilla 1 | Mensaje "La ventanilla 1 está atendiendo al turno D-011..."; la cola no cambia. | Correcto |
| CP-08 | Error de base de datos | Llamada con fallo en la actualización | Se informa el error; el turno permanece en la cola en espera y la ventanilla queda libre. | Correcto |
| CP-09 | No se presentó | Llamar, volver a llamar y marcar no presentado | Con una llamada no se permite marcarlo; no se admite una tercera llamada; el turno queda NO_SE_PRESENTO y el siguiente es P-015. | Correcto |
| CP-10 | Fin de atención | Llamar y finalizar | El turno queda ATENDIDO y la ventanilla libre; una segunda finalización produce error. | Correcto |
| CP-11 | Emisión de turno | Emitir un turno de pagos | Se crea P-020 al final de la cola; espera estimada 6 x 5 / 2 = 15 min. | Correcto |
| CP-12 | Código del turno | Números 7 y 1000 | Código "P-007"; el número 1000 produce error. | Correcto |
| CP-13 | Ventanilla sin trámites | Ventanilla 2 abierta, con cajero y sin trámites | Mensaje "La ventanilla 2 no tiene trámites asignados." | Correcto |
| CP-20 | Pantalla de sala al iniciar | Cargar los turnos del día | El último turno llamado es D-011 en la ventanilla 1, el de llamada más reciente. | Correcto |

## Casos de uso Autenticar Usuario y Cerrar Sesion

Clase de prueba: [`AutenticacionTest`](../src/test/java/banco/turnos/servicio/AutenticacionTest.java). Usuarios de ejemplo: `recepcion`, `cajero` y `gerente`, con contraseña `1234`.

| Id | Caso | Entrada | Resultado esperado | Resultado obtenido |
|---|---|---|---|---|
| CP-14 | Datos correctos | `cajero` / `1234` | Se inicia la sesión con rol Cajero. | Correcto |
| CP-15 | Contraseña incorrecta | `gerente` / `0000` | Mensaje "Usuario o contraseña incorrectos."; no hay sesión. | Correcto |
| CP-16 | Usuario inexistente | `pedro` / `1234` | Mensaje "Usuario o contraseña incorrectos." | Correcto |
| CP-17 | Campos vacíos | Usuario y contraseña vacíos | Mensaje "Escriba el usuario y la contraseña." | Correcto |
| CP-18 | Cerrar sesión | Iniciar sesión como `recepcion` y cerrar sesión | No queda usuario en sesión. | Correcto |
| CP-19 | Contraseña cifrada | Resumen de `1234` | Se guarda el resumen SHA-256 y no el texto `1234`. | Correcto |

## Estructura de datos

Clase de prueba: [`ColaEnlazadaTest`](../src/test/java/banco/turnos/estructuras/ColaEnlazadaTest.java).

| Caso | Entrada | Resultado esperado | Resultado obtenido |
|---|---|---|---|
| Vacía | Cola nueva | `estaVacia()` verdadero y `tamano()` igual a 0 | Correcto |
| Vacía | `desencolar()` | Excepción "La cola está vacía." | Correcto |
| Vacía | `frente()` | Excepción | Correcto |
| Vacía | `encolar(null)` | Excepción; la cola sigue vacía | Correcto |
| Un elemento | `encolar("P-014")` | Tamaño 1 y frente P-014 | Correcto |
| Un elemento | `frente()` | El elemento no se retira | Correcto |
| Un elemento | `desencolar()` | Devuelve P-014 y la cola queda vacía | Correcto |
| Varios elementos | Encolar P-014, P-015 y P-016 | Se retiran en orden de llegada | Correcto |
| Varios elementos | `aArreglo()` y `toString()` | "frente -> A -> B -> null" | Correcto |

Resultado de la ejecución: 29 pruebas, 0 fallos.
