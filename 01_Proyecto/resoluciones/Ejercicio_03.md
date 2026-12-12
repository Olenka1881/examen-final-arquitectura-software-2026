# Ejercicio 3 - MVC y persistencia transaccional

## Arquitectura y modelo

Paquete `ejercicio03`: controller, service, repository y entity. Los controladores MVC y API comparten `CatalogoService`, `SolicitudService` y `DashboardService`.
Vistas Thymeleaf: dashboard, clientes, tecnicos, solicitudes, nueva, detalle y error.
Entidades Cliente, Tecnico, Solicitud e HistorialEstado con relaciones ManyToOne; Idempotencia añade OneToOne para la pregunta 4.
PostgreSQL contiene PK, FK restrictivas, documentos/códigos únicos, rango de equipos, importes no negativos, enumeraciones y vínculo técnico para estados que lo requieren. Flyway versiona el esquema.

CRUD completo de clientes/técnicos, validación Bean Validation y controles de duplicidad en servicio y base. Eliminación rechazada con vínculos. Se puede inactivar técnicos sin borrar su historial.
CrearSolicitud acepta exclusivamente clienteId, tipo, equipos y prioridad. No acepta costo ni estado ni versión de entidad. Transicion recibe una versión esperada para comparar; JPA es quien incrementa @Version.
No se expone edición o borrado general de solicitudes; toda gestión ocurre mediante la máquina de estados, preservando solicitudes terminales e historial.
El tipo corporativo aplicado se congela en la solicitud: editar el tipo actual del cliente no modifica el importe anterior.

## Atomicidad y concurrencia

`SolicitudService.transicionar` es @Transactional. Carga entidad, compara versión esperada, valida técnico activo/compatible y delega al estado concreto.
La actualización de estado usa UPDATE con @Version. Antes del commit AuditoriaObserver inserta historial. Si una escritura falla, todo revierte. La notificación se difiere hasta AFTER_COMMIT.
La comparación explícita detecta una versión ya obsoleta; @Version cubre la carrera entre dos transacciones que leyeron la misma versión. El segundo commit devuelve HTTP 409.

Prueba de rollback: agrega temporalmente CHECK(detalle <> 'FORZAR_ROLLBACK') a historial, intenta cancelar con ese motivo y verifica estado REGISTRADA, versión 0, un solo historial inicial y cero notificaciones. La restricción se retira en finally.
Prueba concurrente: dos PATCH simultáneos con versión 0 producen exactamente un 200 y un 409, un solo nuevo historial y una notificación.

## Filtros, Query Methods y dashboard

Specifications combina con AND estado, prioridad, técnico, cliente y fechas. Inicio del día inclusive, final exclusivo del día siguiente en America/Lima, evitando perder fracciones del último segundo.
Web: 10 registros por página, filtros preservados al paginar. API: page desde 0, size por defecto 10 y entre 1 y 100. Orden fechaRegistro DESC e ID DESC para desempatar.

Query Methods utilizados realmente: findByDocumento, findAllByOrderByNombreAsc (ambos catálogos), existsByClienteId, existsByTecnicoId, findBySolicitudIdOrderByFechaCambioAscVersionResultanteAsc, countByEstado, countByPrioridadInAndEstadoNotIn y countByTecnicoIdAndEstadoIn. Los ingresos usan una consulta JPQL agregada.
Dashboard comparte servicio en MVC/API y obtiene conteos e ingresos de la base. REPEATABLE_READ mantiene una instantánea consistente entre indicadores.

## Datos reproducibles y pruebas

12 clientes, 4 corporativos, 6 técnicos con especialidades variadas y uno inactivo. 60 solicitudes: 10 en cada estado, 160 historiales coherentes. Seed bajo bloqueo transaccional y solo en base vacía.
Estado inicial de la semilla: total 60; urgentes/críticas abiertas 26; ingresos resueltos S/ 4172.55; carga por técnicos 1 a 6: 5, 5, 10, 5, 5, 0. Son valores esperados de semilla; la web consulta cifras reales.
17 pruebas de integración sobre PostgreSQL: CRUD, documento único, eliminación restringida, compatibilidad, rollback, carreras, filtros con todos los criterios y días inclusivos, paginación, dashboard, semilla y renderizado de vistas con registros creados por API.
