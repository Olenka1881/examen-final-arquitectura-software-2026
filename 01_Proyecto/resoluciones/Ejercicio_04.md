# Ejercicio 4 - API REST y despliegue

Web: https://olenka-ef-soporte.onrender.com
API base: https://olenka-ef-soporte.onrender.com/api
Repositorio público: https://github.com/Olenka1881/examen-final-arquitectura-software-2026

## Contratos y respuestas

|Método y ruta|Operación|
|---|---|
|GET /api/clientes|Listado de DTO de clientes|
|POST /api/clientes|Alta, documento único, 201|
|PUT /api/clientes/{id} / DELETE|Actualización / eliminación restringida|
|GET /api/tecnicos / POST / PUT / DELETE|CRUD de técnicos|
|GET /api/solicitudes|Filtros combinados, page y size|
|GET /api/solicitudes/{id}|Detalle, desglose, estado y versión|
|POST /api/solicitudes|Cálculo automático e Idempotency-Key|
|PATCH /api/solicitudes/{id}/estado|Destino, versión y datos requeridos|
|GET /api/solicitudes/{id}/historial|Historial en orden cronológico|
|GET /api/dashboard|Indicadores compartidos con MVC|

200 consulta/cambio y repetición idempotente; 201 creación; 400 datos inválidos; 404 recurso inexistente; 409 duplicidad, transición inválida o versión obsoleta. Error uniforme: codigo, mensaje, fecha. No se filtran trazas al cliente.
Los DTO son records específicos. Campos JSON desconocidos se rechazan con 400, evitando inyección de costo/estado/versión al registrar.

## Idempotencia persistente y concurrente

Idempotency-Key obligatorio (1-120 caracteres). La huella SHA-256 usa los cuatro campos tipados en orden fijo; no depende del orden de atributos JSON.
Un bloqueo pg_advisory_xact_lock por hash de clave serializa la creación incluso entre procesos. Al adquirirlo se consulta Idempotencia: misma huella devuelve 200 y mismo ID; distinta huella devuelve 409.
Clave PK y vínculo único en base, solicitud e idempotencia en la misma transacción. Si falla el POST no se consume la clave. READ COMMITTED permite ver el commit anterior después de esperar por el bloqueo. Una colisión de hash solo serializa claves distintas y no las confunde.
La prueba concurrente lanza seis POST con la misma clave: un 201, cinco 200, una solicitud y un historial.

## Hosting, configuración y evidencias

Render despliega una imagen Docker con Java 21, Spring Boot y Thymeleaf, más PostgreSQL externo al contenedor. HTTPS lo termina Render. Credenciales solo por variables DB_HOST, DB_NAME, DB_USER y DB_PASSWORD; ninguna credencial se incluye en el repositorio/ZIP.
Docker multi-stage, ejecución como usuario sin privilegios, healthcheck /actuator/health y Flyway al arranque. render.yaml permite reproducir ambos recursos sin configurar secretos manualmente.
La base gratuita de Render caduca 30 días después de su creación; el servicio gratuito puede dormir por inactividad. Para uso posterior hay que respaldar y migrar o elegir un plan persistente sin caducidad.

Colección EF.postman_collection.json: 14 peticiones y 22 aserciones. Cubre creación, repetición de clave, conflicto de contenido, cantidad inválida, inexistente, transición válida/invalidada, versión obsoleta, filtros, historial, dashboard y lectura del registro en Thymeleaf.
Ejecución pública: ejecutada; consultar Newman_produccion.json y Newman_produccion.txt.
Persistencia después de reiniciar: verificada; consultar Persistencia_antes_reinicio.json y Persistencia_despues_reinicio.json.
