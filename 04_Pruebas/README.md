# Evidencias verificables

Los XML TEST-* y TXT por clase son resultados JUnit originales sobre PostgreSQL 17. Maven_verify.txt contiene el registro de compilación/pruebas.
Newman_local y Newman_produccion contienen las peticiones, respuestas y aserciones reales. El JSON de Newman es verificable y la colección se puede importar a Postman.
Resumen_verificacion.json resume los reportes sin sustituirlos.
Persistencia_antes_reinicio y Persistencia_despues_reinicio comparan el mismo registro creado por API en la URL pública.
El error SQL prueba_rollback del log es intencional: demuestra que el rechazo al insertar historial revierte el estado.
Las pruebas pueden ejecutarse en orden diferente; cada prueba de integración reinicia exclusivamente soporte_test.
