# Examen final - Arquitectura de Software

**MUÑOZ CASTRO, OLENKA** · UPSJB · Ingeniería de Sistemas · VIII · Ica · Semestre 2026-II · 12/12/2026.
Docente: Ing. Luis Alfredo Castillón Siguas. Código de estudiante y modalidad: no proporcionados.

**Web:** https://olenka-ef-soporte.onrender.com  
**API:** https://olenka-ef-soporte.onrender.com/api  
**GitHub:** https://github.com/Olenka1881/examen-final-arquitectura-software-2026

## Cada ejercicio por separado

1. [Refactorización y cálculo](01_Proyecto/resoluciones/Ejercicio_01.md): seis defectos, STUPID, fórmula y 14 pruebas.
2. [Patrones y flujo](01_Proyecto/resoluciones/Ejercicio_02.md): Adapter, clases State, dos Observer y 14 pruebas.
3. [MVC y PostgreSQL](01_Proyecto/resoluciones/Ejercicio_03.md): CRUD, transacciones, filtros, dashboard y 17 pruebas de integración.
4. [API y hosting](01_Proyecto/resoluciones/Ejercicio_04.md): DTO, idempotencia, despliegue, Postman y persistencia.

## Requisitos y ejecución local

Java 21, Maven 3.9+, PostgreSQL 17+; Docker Compose es alternativa para ejecutar sin instalar Java/PostgreSQL.

Con Docker, desde `01_Proyecto`: copiar `.env.example` a `.env`, definir DB_PASSWORD y ejecutar `docker compose up --build -d`.
Abrir http://localhost:8080. El volumen pgdata conserva los datos. Detener con `docker compose stop`; reanudar con `docker compose start`.

Sin Docker: crear base vacía soporte y usuario con permisos; configurar DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD en el entorno.
Ejecutar desde `01_Proyecto`: `mvn spring-boot:run`, o `mvn package -DskipTests` y `java -jar target/soporte-1.0.0.jar`.
APP_SEED=true carga 12 clientes, 6 técnicos, 60 solicitudes y 160 historiales una sola vez. No ejecutar scripts manualmente antes de Flyway.

PowerShell de ejemplo (reemplazar los valores locales):

```powershell
$env:DB_HOST='localhost'
$env:DB_PORT='5432'
$env:DB_NAME='soporte'
$env:DB_USER='soporte'
$env:DB_PASSWORD='SU_CLAVE_LOCAL'
mvn spring-boot:run
```

## Pruebas reproducibles

Crear una base **exclusiva de pruebas** `soporte_test`. La suite vacía únicamente la base configurada para pruebas; nunca apuntarla a la base de producción.

```powershell
$env:JDBC_DATABASE_URL='jdbc:postgresql://localhost:5432/soporte_test'
$env:DB_USER='soporte'
$env:DB_PASSWORD='SU_CLAVE_LOCAL'
$env:APP_SEED='false'
mvn verify
```

45 pruebas JUnit: 14 cálculo, 14 patrones, 17 integración; resultados XML/TXT en `04_Pruebas`.
El workflow `.github/workflows/tests.yml` ejecuta la misma suite con PostgreSQL 17 en GitHub Actions.
Postman: importar colección y entorno; configurar baseUrl a la URL pública. Alternativa CLI:

```text
npx newman run 04_Pruebas/EF.postman_collection.json --env-var baseUrl=https://olenka-ef-soporte.onrender.com --reporters cli,json --reporter-json-export resultado.json
```

La colección crea datos ficticios adicionales y genera una clave nueva en cada ejecución.
Estado de verificación pública: Postman ejecutado; persistencia tras reinicio verificada.

## Uso

Dashboard calcula indicadores desde la base. Clientes/técnicos permiten crear, editar y eliminar si no tienen solicitudes.
Solicitudes permite combinar los seis filtros y navegar páginas de 10. Registrar calcula el costo automáticamente.
En detalle se ve el desglose y el historial y se elige la siguiente transición permitida. Estado terminal cierra la gestión.
Prioridad CRITICA se envía sin tilde en JSON. Fechas desde/hasta son yyyy-MM-dd, días inclusivos en America/Lima.
La versión en PATCH es una precondición de concurrencia; no es una asignación libre a la entidad.

## Hosting y límites

Instrucciones y evidencia en `05_Hosting`. Render gratuito puede dormir y tarda en arrancar; PostgreSQL gratuito vence a los 30 días. Respaldar/migrar antes de vencer para conservar datos a largo plazo.
Esta es una demostración académica con datos ficticios y notificación por consola. No incluye login/roles ni envío de correo real. Para producción se requieren esas capacidades y una política de acceso.
No existe edición o borrado general de solicitudes: se conserva toda su trazabilidad y se gestiona mediante transiciones.

## Entrega

`01_Proyecto/`, `02_BaseDatos/`, `03_Diagramas/`, `04_Pruebas/`, `05_Hosting/`, `06_Informe.pdf`, `07_UsoIA.pdf`, `README.md` y render.yaml.
El ZIP excluye herramientas descargadas, secretos y .git. Incluye el JAR compilado y las fuentes; las pruebas de integración necesitan PostgreSQL.

## Documentación ilustrada

06_Informe.pdf contiene capturas comentadas junto a cada ejercicio. 04_Pruebas/Evidencias_visuales.pdf reúne las figuras y los UML; 04_Pruebas/Capturas conserva las imágenes originales y su índice con fuentes. Incluye dashboard, CRUD, formulario, costos, estados, filtros, JUnit, API, rollback, hosting y persistencia tras reinicio.
