# 2. Diseño de la funcionalidad «Llamar al siguiente cliente»

El código está organizado en paquetes, uno por capa:

| Paquete | Capa | Clases |
|---|---|---|
| `banco.turnos.interfaz` | Interfaz («boundary») | `Aplicacion`, `VentanaPrincipal`, `PanelColas`, `PantallaSala`, `PanelConfiguracion`, `PanelReportes` |
| `banco.turnos.servicio` | Control («control») | `GestorTurnos` |
| `banco.turnos.modelo` | Modelo («entity») | `Turno`, `Ventanilla`, `Tramite`, `Cajero`, `EstadoTurno` |
| `banco.turnos.estructuras` | Estructura de datos | `ColaEnlazada<T>`, `Nodo<T>` |
| `banco.turnos.datos` | Acceso a datos | `ConexionBD`, `TurnoDAO`, `ConfiguracionDAO`, `ReporteDAO` |

La interfaz solo habla con `GestorTurnos`. `GestorTurnos` usa las colas, el modelo y los DAO. Solo los DAO usan JDBC.

## Diagrama de clases

![Diagrama de clases](diagramas/2_clases.png)

## Diagrama de secuencia

Incluye las validaciones de la entrada y el tratamiento de errores. Todos los mensajes de error se muestran con `JOptionPane` desde `VentanaPrincipal.mostrarError()`.

- **Validaciones:** un fragmento `opt` por cada comprobación (ventanilla inexistente, cerrada u ocupada), igual que los `if` del método `llamarSiguiente`.
- **`loop`:** recorre los trámites de la ventanilla y compara el frente de cada cola.
- **`opt` de colas vacías:** muestra el aviso cuando ninguna cola tiene clientes.
- **`alt` final:** separa el caso en que la base de datos falla (el turno sigue en la cola) del caso en que se guarda bien (el turno sale de la cola).

![Diagrama de secuencia](diagramas/3_secuencia.png)

## Decisiones importantes

1. **Primero se guarda y después se saca de la cola.** `GestorTurnos` consulta el frente con `frente()` sin retirarlo y modifica una copia del turno. Solo si la base de datos confirma el cambio hace `desencolar()`. Si falla, la cola queda igual (prueba CP-08).
2. **Cómo se elige el turno.** Se compara la hora de emisión del frente de cada cola y gana la más antigua. Cada cola ya está ordenada por llegada, así que basta mirar los frentes.
3. **Las colas se reconstruyen al abrir el programa.** `cargarDesdeBaseDeDatos()` lee los turnos «en espera» de hoy ordenados por hora y los encola. Así no se pierde el orden si se cierra la aplicación. Como solo se cargan los turnos de hoy, la numeración empieza en 001 cada día.
4. **Modo demostración.** Si no hay conexión con PostgreSQL, el programa puede abrirse con los datos del ejemplo en memoria. En ese modo, `turnoDAO` es `null` y no se guarda nada. Las pruebas JUnit usan este mismo modo.
