# 1. Modelado de requisitos: casos de uso

## Actores

| Actor | Qué hace en el sistema |
|---|---|
| Recepcionista | Entrega los turnos a los clientes y los orienta. |
| Cajero | Llama al siguiente cliente desde su ventanilla y registra el fin de la atención. |
| Gerente | Configura las ventanillas del día y consulta los tiempos promedio. |

El cliente no usa el sistema directamente: recibe su número del recepcionista y mira la pantalla de sala.

## Diagrama de casos de uso

```mermaid
flowchart LR
    REC["«actor»<br/>Recepcionista"]
    CAJ["«actor»<br/>Cajero"]
    GER["«actor»<br/>Gerente"]

    subgraph SIS["Sistema de turnos"]
        CU1(["Solicitar turno"])
        CU2(["Calcular tiempo<br/>estimado de espera"])
        CU3(["Llamar al siguiente cliente"])
        CU4(["Mostrar turno en<br/>pantalla de sala"])
        CU5(["Volver a llamar"])
        CU6(["Marcar no presentado"])
        CU7(["Registrar fin de atención"])
        CU8(["Configurar ventanillas"])
        CU9(["Consultar tiempos promedio"])
    end

    REC --- CU1
    CAJ --- CU3
    CAJ --- CU7
    GER --- CU8
    GER --- CU9

    CU1 -.->|"«include»"| CU2
    CU3 -.->|"«include»"| CU4
    CU5 -.->|"«extend»"| CU3
    CU6 -.->|"«extend»"| CU5
```

- **«include»:** al solicitar un turno siempre se calcula el tiempo estimado de espera. Al llamar a un cliente, el turno siempre aparece en la pantalla de sala.
- **«extend»:** «Volver a llamar» solo ocurre si el cliente no acude a la primera llamada. «Marcar no presentado» solo ocurre si tampoco acude a la segunda.

## Descripción del caso de uso elegido: Llamar al siguiente cliente

| | |
|---|---|
| **Caso de uso** | Llamar al siguiente cliente |
| **Actor** | Cajero |
| **Propósito** | Atender a los clientes en orden justo, según el tiempo que llevan esperando. |
| **Resumen** | El cajero pulsa «Llamar siguiente». El sistema compara el primer turno de cada cola de los trámites que atiende la ventanilla y llama al que más tiempo lleva esperando. El turno sale de la cola, pasa a la ventanilla y aparece en la pantalla de sala. |
| **Precondiciones** | La ventanilla está configurada por el gerente para el día. |

| Acción del actor | Respuesta del sistema |
|---|---|
| 1. El cajero pulsa **Llamar siguiente** en su ventanilla. | 2. El sistema comprueba que la ventanilla existe (1 a 5), que está abierta, que está libre y que tiene trámites asignados. |
| | 3. El sistema mira el frente de la cola de cada trámite de la ventanilla y elige el turno que llegó primero. |
| | 4. El sistema guarda la llamada en la base de datos: estado «en atención», hora de llamada y ventanilla. |
| | 5. El sistema saca el turno de la cola y lo coloca junto a la ventanilla en la vista administrativa. |
| | 6. La pantalla de sala muestra, por ejemplo, «P-014 — Diríjase a la VENTANILLA 3». |

**Cursos alternos**

1. **Paso 2:** si la ventanilla no existe, está cerrada, está ocupada o no tiene trámites, el sistema muestra el mensaje correspondiente y no hace nada más. Por ejemplo: «La ventanilla 5 está cerrada.»
2. **Paso 3:** si todas las colas de sus trámites están vacías, el sistema muestra «No hay clientes esperando para los trámites de la ventanilla N (…).»
3. **Paso 4:** si la base de datos falla, el sistema muestra el error y el turno **sigue en la cola**.
4. **Después del paso 6:** si el cliente no acude, el cajero pulsa **Volver a llamar** (máximo dos llamadas). Si tampoco acude, pulsa **No se presentó**: el turno queda como «no se presentó» y no puede volver a la cola.
5. **Después del paso 6:** cuando termina de atender, el cajero pulsa **Fin de atención** y la ventanilla queda libre.

| **Postcondiciones** | El turno está «en atención» en la ventanilla y ya no está en la cola. |
|---|---|

**Ejemplo del enunciado:** hay 6 personas en pagos y 2 en tarjetas. La ventanilla 3 atiende ambos trámites. P-014 lleva 22 minutos esperando y T-005 lleva 9, así que se llama a **P-014**.

## Descripción breve de los otros casos de uso

- **Solicitar turno:** el recepcionista pulsa el botón del trámite. El sistema asigna el siguiente número del día (001 a 999), añade el turno **al final** de la cola y muestra las personas por delante y el tiempo estimado.
  - Tiempo estimado = (personas por delante × minutos del trámite) / ventanillas abiertas que lo atienden.
  - Ejemplo: 6 × 5 / 2 = 15 minutos.
- **Configurar ventanillas:** el gerente elige, para cada ventanilla, el cajero, los trámites y si está abierta. El sistema no permite:
  - abrir una ventanilla sin cajero o sin trámites;
  - poner a un cajero en dos ventanillas;
  - cerrar una ventanilla que está atendiendo.
- **Consultar tiempos promedio:** el gerente escribe un rango de fechas y ve, por trámite, la espera promedio y la atención promedio.
