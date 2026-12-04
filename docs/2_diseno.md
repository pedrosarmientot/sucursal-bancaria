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

1. El turno sale de la cola solo después de guardarse en la base de datos. Se modifica una copia del turno, y si la base de datos falla el turno sigue en la cola sin cambios.
2. Como cada cola está en orden de llegada, para elegir el siguiente turno basta con comparar los frentes de las colas.
3. Al iniciar, `cargarDesdeBaseDeDatos()` lee los turnos del día: los que están en espera vuelven a su cola y los que están en atención vuelven a su ventanilla.
4. Al iniciar sesión, `Autenticacion` compara el resumen SHA-256 de la contraseña escrita con el guardado en la tabla `usuario`. Cada rol ve solo sus pestañas. Cerrar sesión vuelve a la ventana de inicio de sesión.
