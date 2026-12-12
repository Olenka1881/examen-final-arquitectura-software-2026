# Matriz de requisitos y evidencia

|Ejercicio / criterio|Implementación|Evidencia|
|---|---|---|
|1. Seis defectos y STUPID|resoluciones/Ejercicio_01.md e Informe, sección 01|Duplications, Tight coupling y Untestability justificados|
|1. Dinero, DRY y desglose|ejercicio01/Calculadora, TipoServicio y Prioridad|14 ejecuciones CalculadoraTest sin fallos|
|1. Validaciones y casos límite|Calculadora.validar y Bean Validation|1, 3, 5, 6, 10; 0/11; inválido/nulo; corporativa crítica|
|2. Adapter sin cambiar método legado|Notificador, LegacyAdapter, NotificadorLegacy|Notificador sustituible e invocación verificada con spy|
|2. State concreto y contexto|Workflow y clases Registrada, Asignada, EnAtencion, EnEspera, Terminal|14 WorkflowTest, sin switch central de transiciones|
|2. Dos Observer y evento único|AuditoriaObserver, ClienteObserver, Workflow.Evento|UUID único, historial por versión y una notificación por commit|
|2. UML e integración del cálculo|03_Diagramas y SolicitudService|Clases, secuencia, PDF/PNG y Mermaid editable|
|2. Ocho escenarios y rechazos sin eventos|WorkflowTest e IntegrationTest|Flujo, espera, cancelación, diagnóstico, técnico, salto, repetición, terminal|
|3. Entidades, relaciones y restricciones|ejercicio03/entity y Flyway V1|PostgreSQL 17 real; validación de esquema al iniciar|
|3. CRUD de clientes/técnicos|CatalogoService, WebController y ApiController|crudClientesYTecnicos y documentoUnicoYEliminacionRestringida|
|3. Técnico activo compatible, espera y terminales|SolicitudService y Workflow|incompatibilidadEInactividadNoEmiten, flujoEsperaConservaTecnicoYTerminal|
|3. Transacción y rollback|@Transactional y BEFORE_COMMIT de AuditoriaObserver|rollbackRealDeEstadoEHistorial; CHECK temporal falla en PostgreSQL|
|3. Concurrencia por @Version|Solicitud.version, comparación explícita y UPDATE optimista|versionObsoleta y actualizacionesSimultaneas: un 200 y un 409|
|3. Filtros, páginas, orden y Query Methods|Specifications, Pageable y repositorios|filtrosCombinadosYDiasInclusivos y seedSesentaHistorialCoherenteYPaginacion|
|3. Dashboard desde base|DashboardService con agregados e instantánea consistente|dashboardDinamico; captura 05_Hosting/01_Dashboard_publico.jpg|
|3. Datos reproducibles|db/seed.sql y DemoSeed|12 clientes, 4 corporativos, 6 técnicos, 60 solicitudes, 160 historiales|
|4. Endpoints mínimos y DTO|ApiController y shared/Dtos|Newman_produccion: 14 peticiones, 22 aserciones, cero fallos|
|4. HTTP y errores estándar|ErrorHandler|200/201/400/404/409; código, mensaje, fecha|
|4. Idempotencia persistente y simultánea|IdempotenciaService, PK y advisory lock transaccional|idempotenciaConcurrente: un 201, cinco 200 y un mismo ID|
|4. Hosting HTTPS y PostgreSQL separado|Dockerfile y render.yaml|05_Hosting/04_Despliegue_Render.png; web pública activa|
|4. API visible en web|MVC y API comparten SolicitudService|05_Hosting/03_Registro_API_en_web.jpg y petición 14 de Newman|
|4. Persistencia tras reinicio|PostgreSQL independiente del proceso web|Persistencia_antes_reinicio.json y Persistencia_despues_reinicio.json: entidad e historial idénticos|
|4. Clave idempotente tras reinicio|Tabla idempotencias|Idempotencia_tras_reinicio.json: HTTP 200, mismo ID 61, total 61 sin duplicación|
|4. Repositorio accesible y CI|GitHub público y workflow PostgreSQL|GitHub_Actions.json, conclusión success, commit 9d3996f|
|Presentación|README, cinco carpetas y dos informes PDF|ZIP MUÑOZ_CASTRO_OLENKA_EF.zip con fuentes y JAR compilado|

Los nombres de prueba corresponden a los archivos fuente y a los reportes JUnit originales adjuntos. La colección agrega una solicitud ficticia a las 60 de semilla: por eso el dashboard de la evidencia pública muestra 61.
