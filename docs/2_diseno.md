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

```mermaid
classDiagram
    direction LR

    class VentanaPrincipal {
        <<boundary>>
        -gestor : GestorTurnos
        -sala : PantallaSala
        -panelColas : PanelColas
        -ejecutar(accion : Runnable) void
        -mostrarError(e : RuntimeException) void
        -actualizar() void
    }
    class PanelColas {
        <<boundary>>
        #paintComponent(g : Graphics) void
    }
    class PantallaSala {
        <<boundary>>
        +actualizar() void
    }

    class GestorTurnos {
        <<control>>
        -tramites : Tramite[]
        -colas : ColaEnlazada~Turno~[]
        -ventanillas : Ventanilla[]
        -ultimoLlamado : Turno
        +llamarSiguiente(numeroVentanilla : int) Turno
        +volverALlamar(numeroVentanilla : int) Turno
        +marcarNoPresentado(numeroVentanilla : int) Turno
        +finalizarAtencion(numeroVentanilla : int) Turno
        +turnosEnCola(tramite : Tramite) Turno[]
        +getUltimoLlamado() Turno
        -guardar(t : Turno) void
    }

    class Turno {
        <<entity>>
        -numero : int
        -horaEmision : LocalTime
        -horaLlamada : LocalTime
        -ventanilla : int
        -estado : EstadoTurno
        -llamadas : int
        +copia() Turno
        +llamar(numeroVentanilla : int, hora : LocalTime) void
        +getCodigo() String
        +getHoraEmision() LocalTime
    }
    class Ventanilla {
        <<entity>>
        -numero : int
        -abierta : boolean
        +isAbierta() boolean
        +estaLibre() boolean
        +getTramites() Tramite[]
        +setTurnoActual(t : Turno) void
    }
    class Tramite {
        <<entity>>
        -codigo : String
        -nombre : String
        -prefijo : char
        -minutosEstimados : int
    }
    class EstadoTurno {
        <<enumeration>>
        EN_ESPERA
        EN_ATENCION
        ATENDIDO
        NO_SE_PRESENTO
    }

    class ColaEnlazada~T~ {
        -frente : Nodo~T~
        -fin : Nodo~T~
        -tamano : int
        +encolar(elemento : T) void
        +desencolar() T
        +frente() T
        +estaVacia() boolean
        +tamano() int
    }
    class Nodo~T~ {
        -dato : T
        -siguiente : Nodo~T~
    }

    class TurnoDAO {
        +actualizar(t : Turno) void
        +insertar(t : Turno) void
        +listarDeHoy(estado : EstadoTurno, tramites : Tramite[]) Turno[]
    }
    class ConexionBD {
        +conectar()$ Connection
    }

    VentanaPrincipal --> GestorTurnos
    VentanaPrincipal *-- PanelColas
    VentanaPrincipal --> PantallaSala
    PanelColas --> GestorTurnos
    PantallaSala --> GestorTurnos

    GestorTurnos "1" *-- "4" ColaEnlazada : colas
    GestorTurnos "1" o-- "5" Ventanilla : ventanillas
    GestorTurnos --> TurnoDAO

    ColaEnlazada "1" --> "0..*" Nodo : frente / fin
    Nodo --> Nodo : siguiente
    ColaEnlazada ..> Turno : guarda turnos

    Ventanilla --> "1..*" Tramite : atiende
    Ventanilla --> "0..1" Turno : turnoActual
    Turno --> "1" Tramite
    Turno --> EstadoTurno

    TurnoDAO ..> ConexionBD : usa
    TurnoDAO ..> Turno
```

## Diagrama de secuencia

Incluye las validaciones de la entrada y el tratamiento de errores. Todos los mensajes de error se muestran con `JOptionPane` desde `VentanaPrincipal.mostrarError()`.

```mermaid
sequenceDiagram
    actor Cajero
    participant VP as :VentanaPrincipal
    participant G as :GestorTurnos
    participant V as :Ventanilla
    participant C as cola:ColaEnlazada
    participant T as :Turno
    participant DAO as :TurnoDAO
    participant BD as PostgreSQL

    Cajero->>VP: pulsa «Llamar siguiente» (ventanilla 3)
    VP->>G: llamarSiguiente(3)

    alt número fuera de 1..5
        G-->>VP: IllegalArgumentException("La ventanilla 6 no existe...")
        VP->>Cajero: mostrarError(mensaje)
    else ventanilla cerrada
        G->>V: isAbierta()
        V-->>G: false
        G-->>VP: IllegalStateException("La ventanilla 5 está cerrada.")
        VP->>Cajero: mostrarError(mensaje)
    else ventanilla ocupada
        G->>V: estaLibre()
        V-->>G: false
        G-->>VP: IllegalStateException("...está atendiendo al turno D-011...")
        VP->>Cajero: mostrarError(mensaje)
    end

    loop por cada trámite de la ventanilla (pagos, tarjetas)
        G->>C: estaVacia()
        C-->>G: false
        G->>C: frente()
        C-->>G: P-014 / T-005
        Note over G: se queda con el que tiene<br/>la hora de emisión más antigua
    end

    alt todas las colas vacías
        G-->>VP: IllegalStateException("No hay clientes esperando...")
        VP->>Cajero: mostrarError(mensaje)
    end

    G->>T: copia()
    T-->>G: llamado
    G->>T: llamado.llamar(3, horaActual)
    G->>DAO: actualizar(llamado)
    DAO->>BD: UPDATE turno SET estado, hora_llamada, numero_ventanilla...

    alt la base de datos falla
        BD-->>DAO: SQLException
        DAO-->>G: RuntimeException("No se pudo actualizar el turno P-014...")
        G-->>VP: (la excepción sigue, el turno queda en la cola)
        VP->>Cajero: mostrarError(mensaje)
    else se guardó bien
        G->>C: desencolar()
        C-->>G: P-014
        G->>V: setTurnoActual(llamado)
        G->>VP: actualizar()
        Note over VP: redibuja las colas (P-014 junto a la<br/>ventanilla 3) y la pantalla de sala
        G-->>VP: llamado
    end
```

## Decisiones importantes

1. **Primero se guarda y después se saca de la cola.** `GestorTurnos` consulta el frente con `frente()` sin retirarlo y modifica una copia del turno. Solo si la base de datos confirma el cambio hace `desencolar()`. Si falla, la cola queda igual (prueba CP-08).
2. **Cómo se elige el turno.** Se compara la hora de emisión del frente de cada cola y gana la más antigua. Cada cola ya está ordenada por llegada, así que basta mirar los frentes.
3. **Las colas se reconstruyen al abrir el programa.** `cargarDesdeBaseDeDatos()` lee los turnos «en espera» de hoy ordenados por hora y los encola. Así no se pierde el orden si se cierra la aplicación. Como solo se cargan los turnos de hoy, la numeración empieza en 001 cada día.
4. **Modo demostración.** Si no hay conexión con PostgreSQL, el programa puede abrirse con los datos del ejemplo en memoria. En ese modo, `turnoDAO` es `null` y no se guarda nada. Las pruebas JUnit usan este mismo modo.
