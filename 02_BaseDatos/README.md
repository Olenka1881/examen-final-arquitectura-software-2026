# Inicialización PostgreSQL

La aplicación ejecuta Flyway V1 al iniciar. No ejecutar el SQL manualmente antes de Flyway en una base nueva.
Crear dos bases vacías: `soporte` para la aplicación y `soporte_test` para pruebas. Ambas pertenecen al usuario indicado por DB_USER.
Configurar DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD o JDBC_DATABASE_URL.

`APP_SEED=true` carga seed.sql una sola vez cuando clientes está vacío, bajo bloqueo transaccional para impedir carreras de arranque.
Datos: 12 clientes, 4 corporativos, 6 técnicos (uno inactivo), 60 solicitudes, 10 por estado, 160 entradas de historial.
Los documentos DEMO, correos example.com y nombres son ficticios.
Las fechas son reproducibles (14/10/2026 a 12/12/2026 en UTC); la consulta por días usa America/Lima.
El costo y el tipo corporativo aplicado quedan almacenados para preservar el importe histórico si se edita el cliente.

El script de semilla es para una base vacía y no es destructivo. No repetirlo manualmente sobre datos existentes.
No borrar el volumen Docker si se desea conservar datos. Los reinicios de web no reinicializan la base.
