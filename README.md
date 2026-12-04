# Cola de atención al cliente en una sucursal bancaria

Trabajo final integrador de Ingeniería de Software II. Ejercicio 28, Equipo 07.

Sistema de turnos para una sucursal bancaria. El recepcionista entrega turnos según el trámite, cada trámite tiene su cola y los cajeros llaman al cliente con mayor tiempo de espera entre los trámites de su ventanilla.

Tecnologías: Java 17, Swing, PostgreSQL (JDBC) y JUnit 5. Las colas se implementan con una cola enlazada propia (`ColaEnlazada` y `Nodo`).

## Estructura

```
src/main/java/banco/turnos/
├── estructuras/   ColaEnlazada, Nodo
├── modelo/        Turno, Ventanilla, Tramite, Cajero, EstadoTurno, Usuario, Rol
├── datos/         ConexionBD, TurnoDAO, ConfiguracionDAO, ReporteDAO, UsuarioDAO
├── servicio/      GestorTurnos, Autenticacion
└── interfaz/      VentanaInicioSesion, VentanaPrincipal, PanelColas, PantallaSala, PanelConfiguracion, PanelReportes
src/test/java/     pruebas JUnit
db/                scripts SQL
docs/              documentación y diagramas
ea/                proyecto de Enterprise Architect
```

## Documentación

1. [Modelado de requisitos](docs/1_casos_de_uso.md)
2. [Diseño de la funcionalidad](docs/2_diseno.md)
3. [Diseño de la base de datos](docs/3_base_de_datos.md)
4. [Casos de prueba](docs/4_casos_de_prueba.md)
5. [Proyecto de Enterprise Architect](docs/5_enterprise_architect.md)

## Instalación

Requisitos: JDK 17 o superior, Maven y PostgreSQL.

### Base de datos

```powershell
psql -U postgres -c "CREATE DATABASE sucursal_bancaria"
```

```powershell
psql -U postgres -d sucursal_bancaria -f db/01_crear_bd.sql
```

```powershell
psql -U postgres -d sucursal_bancaria -f db/02_datos_prueba.sql
```

Si `psql` no está en el PATH, se utiliza la ruta completa, por ejemplo `"C:\Program Files\PostgreSQL\19\bin\psql.exe"`. Para evitar problemas con las tildes en la consola de Windows: `$env:PGCLIENTENCODING = "UTF8"`.

El script de datos de prueba calcula las horas a partir de la hora de ejecución, por lo que conviene ejecutarlo antes de iniciar el programa.

### Conexión

Los datos de conexión se leen de `config/db.properties`, que no forma parte del repositorio:

```powershell
Copy-Item config/db.properties.example config/db.properties
```

También pueden definirse las variables de entorno `BANCO_DB_URL`, `BANCO_DB_USUARIO` y `BANCO_DB_CONTRASENA`.

### Ejecución

```powershell
mvn compile exec:java
```

```powershell
mvn test
```

La clase principal es `banco.turnos.interfaz.Aplicacion`. Si no hay conexión con PostgreSQL, el programa permite iniciar con datos de ejemplo en memoria.

### Usuarios de prueba

Al iniciar, el programa solicita usuario y contraseña. Cada rol ve solo sus opciones:

| Usuario | Contraseña | Rol | Opciones |
|---|---|---|---|
| `recepcion` | `1234` | Recepcionista | Recepción |
| `cajero` | `1234` | Cajero | Ventanillas |
| `gerente` | `1234` | Gerente | Configuración del día y Reportes |

El botón Cerrar sesión vuelve a la ventana de inicio de sesión.

## Situación de ejemplo

Con los datos de prueba cargados, la cola de pagos tiene P-014 al frente con 22 minutos y la de tarjetas T-005 con 9 minutos. Al iniciar sesión como `cajero` y seleccionar Llamar siguiente en la ventanilla 3, P-014 sale de la cola, se ubica junto a la ventanilla 3 y se muestra en la pantalla de sala.
