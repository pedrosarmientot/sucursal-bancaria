# 4. Casos de prueba

Las pruebas están hechas con JUnit 5 y se ejecutan con `mvn test`.

## Pruebas del caso de uso «Llamar al siguiente cliente»

Archivo: [`GestorTurnosTest.java`](../src/test/java/banco/turnos/servicio/GestorTurnosTest.java).

Condiciones de partida: la situación de ejemplo en memoria, creada a las 10:00.
- Pagos: P-014 a P-019; P-014 lleva 22 minutos.
- Tarjetas: T-005 y T-006; T-005 lleva 9 minutos.
- Ventanilla 3 libre, con pagos y tarjetas.
- Ventanilla 1 ocupada con D-011.
- Ventanilla 5 cerrada.

| Id | Caso | Entrada | Resultado esperado | Resultado obtenido |
|---|---|---|---|---|
| CP-01 | Ejemplo del enunciado | Llamar desde la ventanilla 3 | Se llama a P-014. La cola de pagos baja de 6 a 5 y su nuevo frente es P-015. P-014 queda en la ventanilla 3. | Correcto |
| CP-02 | Llamadas seguidas | Llamar y finalizar 8 veces en la ventanilla 3 | Orden: P-014, P-015, P-016, P-017, T-005, P-018, T-006, P-019 | Correcto |
| CP-03 | **Estructura vacía** | Llamar desde la ventanilla 1 sin turnos | Mensaje «No hay clientes esperando para los trámites de la ventanilla 1 (Depósitos y extracciones).» | Correcto |
| CP-04 | **Un solo elemento** | Emitir D-001 y llamar desde la ventanilla 1 | Se llama a D-001 y la cola queda vacía (tamaño 0) | Correcto |
| CP-05 | Ventanilla que no existe | Ventanilla 6 y ventanilla 0 | Mensaje «La ventanilla 6 no existe. Las ventanillas válidas son de la 1 a la 5.» | Correcto |
| CP-06 | Ventanilla cerrada | Ventanilla 5 | Mensaje «La ventanilla 5 está cerrada.» | Correcto |
| CP-07 | Ventanilla ocupada | Ventanilla 1 (atiende D-011) | Mensaje «La ventanilla 1 está atendiendo al turno D-011…». La cola no cambia. | Correcto |
| CP-08 | Falla la base de datos | Llamar con un DAO que simula una conexión perdida | Se muestra el error. El turno sigue en la cola, en espera, y la ventanilla sigue libre. | Correcto |
| CP-09 | No se presentó | Llamar, intentar «no se presentó», volver a llamar dos veces y marcar | Con una sola llamada no se permite marcarlo. La tercera llamada se rechaza. Al marcarlo queda NO_SE_PRESENTO y la siguiente llamada es P-015. | Correcto |
| CP-10 | Fin de atención | Llamar y finalizar | El turno queda ATENDIDO y la ventanilla libre. Finalizar otra vez da error. | Correcto |
| CP-11 | Emitir turno | Emitir un turno de pagos | Se crea P-020 al final de la cola. Espera estimada: 6 × 5 / 2 = 15 min. | Correcto |
| CP-12 | Código del turno | Número 7 y número 1000 | «P-007». El 1000 da error. | Correcto |

## Pruebas de la estructura de datos

Archivo: [`ColaEnlazadaTest.java`](../src/test/java/banco/turnos/estructuras/ColaEnlazadaTest.java).

| Caso | Entrada | Resultado esperado | Resultado obtenido |
|---|---|---|---|
| **Vacía** | Cola nueva | `estaVacia()` = true y `tamano()` = 0 | Correcto |
| **Vacía** | `desencolar()` | Error «La cola está vacía.» | Correcto |
| **Vacía** | `frente()` | Error | Correcto |
| **Vacía** | `encolar(null)` | Error y la cola sigue vacía | Correcto |
| **Un elemento** | `encolar("P-014")` | No está vacía, tamaño 1, frente P-014 | Correcto |
| **Un elemento** | `frente()` | No retira el elemento (sigue el tamaño 1) | Correcto |
| **Un elemento** | `desencolar()` | Devuelve P-014 y la cola queda vacía. Se puede volver a usar. | Correcto |
| Varios | Encolar P-014, P-015 y P-016 | Salen en el mismo orden en que entraron | Correcto |
| Varios | `aArreglo()` y `toString()` | «frente -> A -> B -> null» | Correcto |

**Resultado de la ejecución:** 21 pruebas, 0 fallos.
