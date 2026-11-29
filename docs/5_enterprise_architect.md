# 5. Cómo pasar los diagramas a Enterprise Architect

Los diagramas de esta carpeta están escritos en Mermaid para poder verlos en GitHub. Para la entrega hay que dibujarlos en Enterprise Architect (EA).

## 1. Diagrama de casos de uso
1. Crea un paquete «Requisitos» y dentro un diagrama *Use Case*.
2. Añade los 3 actores y los 9 casos de uso de [1_casos_de_uso.md](1_casos_de_uso.md).
3. Une los actores con sus casos de uso (*Association*). Añade las relaciones *Include* y *Extend* igual que en el diagrama.
4. En el caso de uso «Llamar al siguiente cliente», pega la descripción en la pestaña *Notes* o *Scenarios*.

## 2. Diagrama de clases
1. La forma más fácil de que coincida con el código: *Develop → Source Code → Import Source Directory*. Elige **Java** y la carpeta `src/main/java`. EA crea las clases automáticamente.
2. Crea un diagrama de clases y arrastra las clases que aparecen en [2_diseno.md](2_diseno.md).
3. Pon los estereotipos: «boundary» a las clases de interfaz, «control» a `GestorTurnos` y «entity» a las del modelo.

## 3. Diagrama de secuencia
1. Crea un diagrama *Sequence* y arrastra las clases como líneas de vida: Cajero (actor), VentanaPrincipal, GestorTurnos, Ventanilla, ColaEnlazada, Turno, TurnoDAO y PostgreSQL.
2. Dibuja los mensajes en el orden de [2_diseno.md](2_diseno.md). Al crear cada mensaje, EA deja elegir la operación real de la clase.
3. Añade los fragmentos *alt* (validaciones y error de la base de datos) y *loop* (recorrido de los trámites).

## 4. Base de datos
1. **Diagrama ER:** crea un diagrama *Entity Relationship* con las entidades y las relaciones de [3_base_de_datos.md](3_base_de_datos.md).
2. **Modelo físico:** ejecuta `db/01_crear_bd.sql` en PostgreSQL. En EA usa *Develop → Data Modeling → Import DB Schema from ODBC*. Necesitas instalar el driver *psqlODBC* y crear un origen de datos ODBC que apunte a la base `sucursal_bancaria`. EA importa las tablas con sus claves.
3. Para las consultas, añade una nota en el diagrama con cada consulta de `db/03_consultas.sql` y lo que responde.

## 5. Pruebas
En la clase `GestorTurnos` (o en el caso de uso), abre la pestaña *Testing* y añade los casos de [4_casos_de_prueba.md](4_casos_de_prueba.md) con su entrada, resultado esperado y resultado obtenido.
