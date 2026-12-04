# 1. Modelado de requisitos

## Actores

| Actor | Responsabilidad |
|---|---|
| Usuario | Actor general. Inicia y cierra sesión en el sistema. |
| Recepcionista | Entrega los turnos y orienta a los clientes. |
| Cajero | Llama al siguiente cliente desde su ventanilla y registra el fin de la atención. |
| Gerente | Establece la configuración diaria de las ventanillas y consulta los tiempos promedio. |

Recepcionista, Cajero y Gerente son especializaciones de Usuario (generalización de actores), por lo que heredan los casos de uso Autenticar Usuario y Cerrar Sesion. El cliente no interactúa directamente con el sistema: recibe el turno del recepcionista y consulta la pantalla de sala.

## Diagrama de casos de uso

![Diagrama de casos de uso](diagramas/1_casos_de_uso.png)

- <<include>>: la solicitud de un turno incluye el cálculo del tiempo estimado de espera; la llamada a un cliente incluye la presentación del turno en la pantalla de sala.
- <<extend>>: "Volver a llamar" extiende a "Llamar al siguiente cliente" cuando el cliente no acude a la primera llamada; "Marcar no presentado" extiende a "Volver a llamar" cuando tampoco acude a la segunda.

## Descripción del caso de uso Llamar al siguiente cliente

| | |
|---|---|
| Caso de uso | Llamar al siguiente cliente |
| Actor | Cajero |
| Propósito | Atender a los clientes según el tiempo que llevan esperando. |
| Resumen | El cajero solicita el siguiente cliente. El sistema compara el frente de las colas de los trámites que atiende la ventanilla y llama al turno con mayor tiempo de espera. El turno sale de la cola, queda asignado a la ventanilla y se muestra en la pantalla de sala. |
| Precondiciones | La ventanilla está configurada para la jornada. |

| Acción del actor | Respuesta del sistema |
|---|---|
| 1. El cajero selecciona la opción Llamar siguiente. | 2. El sistema verifica que la ventanilla existe (1 a 5), está abierta, está libre y tiene trámites asignados. |
| | 3. El sistema compara el frente de la cola de cada trámite de la ventanilla y selecciona el turno de menor hora de emisión. |
| | 4. El sistema registra la llamada en la base de datos: estado en atención, hora de llamada y ventanilla. |
| | 5. El sistema retira el turno de la cola y lo muestra junto a la ventanilla en la vista administrativa. |
| | 6. El sistema muestra el turno y la ventanilla en la pantalla de sala. |

Cursos alternos:

1. Paso 2: si la ventanilla no existe, está cerrada, está ocupada o no tiene trámites, el sistema muestra el mensaje correspondiente y finaliza el caso de uso.
2. Paso 3: si las colas de los trámites de la ventanilla están vacías, el sistema muestra el mensaje "No hay clientes esperando para los trámites de la ventanilla N".
3. Paso 4: si falla el registro en la base de datos, el sistema muestra el error y el turno permanece en la cola.
4. Paso 6: si el cliente no acude, el cajero selecciona Volver a llamar (máximo dos llamadas). Si el cliente no acude tras la segunda llamada, el cajero selecciona No se presentó y el turno pasa a ese estado sin posibilidad de reactivarse.
5. Paso 6: al terminar la atención, el cajero selecciona Fin de atención y la ventanilla queda libre.

| | |
|---|---|
| Postcondiciones | El turno se encuentra en atención en la ventanilla y fuera de la cola. |

Ejemplo: con 6 personas en la cola de pagos y 2 en la de tarjetas, la ventanilla 3 atiende ambos trámites. P-014 lleva 22 minutos esperando y T-005 lleva 9, por lo que se llama a P-014.

## Otros casos de uso

- Autenticar Usuario: el usuario escribe su nombre de usuario y contraseña. El sistema busca el usuario, compara el resumen SHA-256 de la contraseña con el almacenado y, si coinciden, abre la ventana principal con las opciones de su rol: Recepción para el recepcionista, Ventanillas para el cajero, y Configuración del día y Reportes para el gerente. Si algún campo está vacío o los datos no coinciden, se muestra un mensaje y no se inicia la sesión.
- Cerrar Sesion: el usuario selecciona Cerrar sesión. El sistema cierra la ventana principal y vuelve a mostrar el inicio de sesión; la pantalla de sala sigue abierta.
- Solicitar turno: el recepcionista selecciona el trámite. El sistema asigna el siguiente número del día (001 a 999), añade el turno al final de la cola correspondiente y muestra las personas por delante y el tiempo estimado de espera, calculado como (personas por delante x minutos del trámite) / ventanillas abiertas que atienden el trámite.
- Configurar ventanillas: el gerente asigna a cada ventanilla un cajero, los trámites que atiende y su estado. No se permite abrir una ventanilla sin cajero o sin trámites, asignar un cajero a dos ventanillas ni cerrar una ventanilla que está atendiendo.
- Consultar tiempos promedio: el gerente indica un período y obtiene, por trámite, el tiempo promedio de espera y de atención.
