# 2. Diseño de la funcionalidad Llamar al siguiente cliente

## Organización en capas

| Paquete | Capa | Clases |
|---|---|---|
| `banco.turnos.interfaz` | Interfaz | `Aplicacion`, `VentanaInicioSesion`, `VentanaPrincipal`, `PanelColas`, `PantallaSala`, `PanelConfiguracion`, `PanelReportes` |
| `banco.turnos.servicio` | Control | `GestorTurnos`, `Autenticacion` |
| `banco.turnos.modelo` | Modelo | `Turno`, `Ventanilla`, `Tramite`, `Cajero`, `EstadoTurno`, `Usuario`, `Rol` |
| `banco.turnos.estructuras` | Estructura de datos | `ColaEnlazada<T>`, `Nodo<T>` |
| `banco.turnos.datos` | Acceso a datos | `ConexionBD`, `TurnoDAO`, `ConfiguracionDAO`, `ReporteDAO`, `UsuarioDAO` |

La interfaz se comunica con `GestorTurnos` y, para el inicio y cierre de sesión, con `Autenticacion`. `GestorTurnos` utiliza las colas, el modelo y las clases de acceso a datos. El acceso a PostgreSQL mediante JDBC se concentra en el paquete `datos`.

## Diagrama de clases

![Diagrama de clases](diagramas/2_clases.png)

## Diagrama de secuencia

![Diagrama de secuencia](diagramas/3_secuencia.png)

- Validaciones: un fragmento `opt` por cada comprobación (ventanilla inexistente, cerrada, ocupada o sin trámites), en el mismo orden que en el método `llamarSiguiente`. Los errores se muestran al usuario mediante `VentanaPrincipal.mostrarError()`.
- `loop`: recorre los trámites de la ventanilla y consulta el frente de cada cola.
- `opt` colas vacías: mensaje cuando ninguna cola tiene clientes.
- `alt` guardar: si falla la base de datos el turno permanece en la cola; si el registro es correcto, el turno se retira de la cola y se asigna a la ventanilla.

## Decisiones de diseño

1. El turno se retira de la cola después de registrar la llamada en la base de datos. `GestorTurnos` consulta el frente sin retirarlo, modifica una copia del turno y ejecuta `desencolar()` solo si la actualización se completa.
2. El turno a llamar es el frente con menor hora de emisión. Como cada cola mantiene el orden de llegada, basta con comparar los frentes.
3. Al iniciar el programa, `cargarDesdeBaseDeDatos()` reconstruye las colas con los turnos en espera del día, ordenados por hora de emisión. La numeración de cada día comienza en 001.
4. Sin conexión a PostgreSQL, el programa puede iniciarse con datos de ejemplo en memoria. Las pruebas JUnit utilizan esta misma configuración.
5. Al iniciar el programa se muestra `VentanaInicioSesion`. `Autenticacion` busca el usuario con `UsuarioDAO` y compara el resumen SHA-256 de la contraseña escrita con el guardado en la tabla `usuario`; la contraseña no se almacena en texto plano. `VentanaPrincipal` muestra solo las pestañas del rol del usuario y el botón Cerrar sesión, que cierra la ventana y vuelve al inicio de sesión. La pantalla de sala permanece abierta.
