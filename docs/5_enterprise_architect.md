# 5. Proyecto de Enterprise Architect

Los diagramas ya están hechos en Enterprise Architect. Abre el archivo [`ea/SucursalBancaria.eap`](../ea/SucursalBancaria.eap) con EA 13.5 o una versión posterior.

## Contenido del proyecto

```
Sucursal Bancaria - Equipo 07
├── 1. Modelo de requisitos
│   └── Diagrama de casos de uso      (actores, casos de uso, «include» y «extend»)
├── 2. Diseño - CU Llamar al siguiente cliente
│   ├── interfaz / servicio / modelo / estructuras / datos   (las clases, una carpeta por capa)
│   ├── Diagrama de clases
│   └── Interacción Llamar al siguiente cliente
│       └── Diagrama de secuencia
└── 3. Diseño de la base de datos
    ├── Modelo conceptual
    │   └── Diagrama entidad-relación  (notación de Chen)
    └── Modelo físico PostgreSQL
        └── Modelo de datos físico     (tablas, columnas, PK, FK, UNIQUE y CHECK)
```

- La descripción expandida del caso de uso «Llamar al siguiente cliente» está en las **notas** del caso de uso: selecciónalo y mira la ventana *Notes*.
- Las clases tienen los mismos atributos y métodos que el código de `src/main/java`.
- Las tablas del modelo físico tienen como base de datos PostgreSQL. Desde EA se puede generar el DDL con *Database Engineering → Generate DDL* y compararlo con `db/01_crear_bd.sql`.

## Imágenes

Las imágenes de `docs/diagramas/*.png` se exportaron desde este proyecto. Si cambias un diagrama en EA, vuelve a exportarlo así: abre el diagrama, menú *Diagram → Save Image to File*, y guárdalo con el mismo nombre en `docs/diagramas`.

## Nota sobre el diagrama entidad-relación

Las relaciones (rombos) se dibujaron con el rombo estándar de EA. El de la caja de herramientas ERD de EA 13.5 no une bien las líneas cuando el diagrama se genera automáticamente. Si tu profesor pide los elementos ERD exactos, cambia cada rombo desde la caja de herramientas *Entity Relationship*: no hay que mover nada más.
