# Cola de atención al cliente en una sucursal bancaria

Trabajo final integrador de Ingeniería de Software II (Ejercicio 28, Equipo 07).

Es un sistema de turnos para una sucursal bancaria:
- El recepcionista entrega un turno según el trámite.
- Cada trámite tiene su cola.
- Los cajeros llaman al cliente que más tiempo lleva esperando entre los trámites de su ventanilla.

Está hecho en Java 17 con Swing y PostgreSQL. Cada cola es una **cola enlazada propia** (`ColaEnlazada` y `Nodo`); no se usan colecciones de `java.util`.

## Estructura del proyecto

```
src/main/java/banco/turnos/
├── estructuras/   ColaEnlazada, Nodo          (estructura de datos propia)
├── modelo/        Turno, Ventanilla, Tramite, Cajero, EstadoTurno
├── datos/         ConexionBD, TurnoDAO, ConfiguracionDAO, ReporteDAO   (JDBC)
├── servicio/      GestorTurnos                (lógica de los casos de uso)
└── interfaz/      ventana principal, vista de colas y pantalla de sala (Swing)
src/test/java/     pruebas JUnit
db/                scripts SQL: creación, datos de prueba y consultas
docs/              casos de uso, diseño, base de datos y casos de prueba (con los diagramas en PNG)
ea/                proyecto de Enterprise Architect con todos los diagramas
```

## Documentación

1. [Casos de uso](docs/1_casos_de_uso.md)
2. [Diseño: diagrama de clases y de secuencia](docs/2_diseno.md)
3. [Base de datos: diagrama ER, modelo físico y consultas](docs/3_base_de_datos.md)
4. [Casos de prueba](docs/4_casos_de_prueba.md)
5. [Proyecto de Enterprise Architect](docs/5_enterprise_architect.md) (`ea/SucursalBancaria.eap`)

## Cómo ejecutarlo

Se necesita JDK 17 o superior, Maven y PostgreSQL.

### 1. Crear la base de datos

Desde la carpeta del proyecto:

```powershell
psql -U postgres -c "CREATE DATABASE sucursal_bancaria"
```

```powershell
psql -U postgres -d sucursal_bancaria -f db/01_crear_bd.sql
```

```powershell
psql -U postgres -d sucursal_bancaria -f db/02_datos_prueba.sql
```

Si las tildes dan problemas en la consola de Windows, ejecute antes `$env:PGCLIENTENCODING = "UTF8"`.

El script de datos de prueba calcula las horas a partir de la hora actual. Ejecútelo justo antes de abrir el programa para ver el ejemplo del enunciado: P-014 con 22 minutos de espera y T-005 con 9.

### 2. Configurar la conexión

La contraseña **no** está en el código. Copie la plantilla y escriba sus datos en `config/db.properties` (este archivo no se sube a GitHub):

```powershell
Copy-Item config/db.properties.example config/db.properties
```

También se pueden usar las variables de entorno `BANCO_DB_URL`, `BANCO_DB_USUARIO` y `BANCO_DB_CONTRASENA`.

### 3. Ejecutar el programa y las pruebas

Ejecutar el programa:

```powershell
mvn compile exec:java
```

Ejecutar las pruebas:

```powershell
mvn test
```

También se puede abrir como proyecto Maven en NetBeans o IntelliJ y ejecutar la clase `banco.turnos.interfaz.Aplicacion`.

Si no hay conexión con PostgreSQL, el programa ofrece abrirse en **modo demostración**, con los datos del ejemplo en memoria (no se guarda nada).

## Probar el ejemplo del enunciado

1. Abra el programa después de cargar `02_datos_prueba.sql`.
2. En la parte inferior verá las colas:
   - pagos: P-014 al frente, con 22 minutos;
   - tarjetas: T-005 al frente, con 9 minutos.
3. En la pestaña **Ventanillas**, pulse **Llamar siguiente** en la ventanilla 3.
4. P-014 sale de la cola y aparece junto a la ventanilla 3. La pantalla de sala muestra «P-014 — Diríjase a la VENTANILLA 3».
