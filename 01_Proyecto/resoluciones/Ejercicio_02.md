# Ejercicio 2 - Adapter, State y Observer

## Adapter

`Notificador` define el contrato propio. `LegacyAdapter` implementa notificar y delega a `NotificadorLegacy.enviar`. El método legado conserva su código.
`ClienteObserver` depende de la interfaz; sustituir el bean por otra implementación no modifica servicios ni estados. La notificación es simulada en consola, sin enviar correos reales.

## State

`Workflow` es el contexto ejecutor y recibe `Contexto` y `Orden`. `EstadoSolicitud` es el contrato y sus implementaciones concretas son `Registrada`, `Asignada`, `EnAtencion`, `EnEspera`, `Terminal`.
El mapa solo selecciona el objeto de estado. Cada clase encapsula los destinos y condiciones; no hay un switch centralizado de transiciones.

|Estado|Destinos y condiciones|
|---|---|
|REGISTRADA|ASIGNADA con técnico; CANCELADA con motivo|
|ASIGNADA|EN_ATENCION con técnico asignado; CANCELADA con motivo|
|EN_ATENCION|RESUELTA con diagnóstico; EN_ESPERA con motivo|
|EN_ESPERA|EN_ATENCION con observación; conserva técnico|
|RESUELTA / CANCELADA|Rechazan todos los cambios, incluso repetición|

## Observer y transacción

`Workflow.Evento` contiene UUID, solicitud, estado anterior/nuevo, detalle, fecha UTC, correo y versión resultante.
Una transición válida publica un único evento en ApplicationEventPublisher. Un rechazo de reglas no publica evento.
`AuditoriaObserver` se suscribe en BEFORE_COMMIT y guarda historial en la misma transacción que la solicitud.
`ClienteObserver` se suscribe en AFTER_COMMIT y usa Notificador. Si falla persistencia no se confirma estado ni historial y no se notifica al cliente.
PK UUID y UNIQUE(solicitud_id, version_resultante) impiden duplicar el historial. Una repetición o versión obsoleta se rechaza sin nuevo evento confirmado.

Adapter aísla una API ajena, State distribuye reglas de transición y Observer permite añadir reacciones sin incorporarlas a cada estado. SRP separa cálculo, flujo, persistencia y presentación; inversión de dependencias desacopla notificaciones.
La entrega incluye diagrama de clases y secuencia de REGISTRADA a ASIGNADA en PDF/PNG y fuentes editables Mermaid.

## Pruebas

`WorkflowTest`: 14 pruebas, incluyendo flujo completo, espera/reanudación, dos cancelaciones válidas, resolución sin diagnóstico, asignación sin técnico, salto inválido, repetición, ambos estados terminales, cancelación/espera sin motivo, reanudación sin observación e inicio sin técnico en contexto.
Todos los rechazos verifican que la colección de eventos no crece y que el contexto no cambia. La integración comprueba conteo real de historial y una única llamada al Adapter por transición confirmada.
