# 5. Proyecto de Enterprise Architect

Los diagramas se encuentran en [`ea/SucursalBancaria.eap`](../ea/SucursalBancaria.eap) (Enterprise Architect 13.5 o superior).

```
Sucursal Bancaria - Equipo 07
├── 1. Modelo de requisitos
│   └── Diagrama de casos de uso
├── 2. Diseño - CU Llamar al siguiente cliente
│   ├── interfaz / servicio / modelo / estructuras / datos
│   ├── Diagrama de clases
│   └── Interacción Llamar al siguiente cliente
│       └── Diagrama de secuencia
└── 3. Diseño de la base de datos
    ├── Modelo conceptual
    │   └── Diagrama entidad-relación
    └── Modelo físico PostgreSQL
        └── Modelo de datos físico
```

- La descripción del caso de uso Llamar al siguiente cliente se encuentra en las notas del elemento.
- Las clases están organizadas en paquetes por capa y coinciden con el código de `src/main/java`.
- Las tablas del modelo físico tienen PostgreSQL como sistema gestor; el DDL puede generarse desde EA y compararse con `db/01_crear_bd.sql`.
- Las imágenes de `docs/diagramas` corresponden a estos diagramas.
