# Evidencia de reinicio

El 12/12/2026 se comprobó el despliegue Live del commit `9d3996fbd419724dcfc3b680fb3a0760cb3fe29f` en Render.

Se ejecutó **Manual Deploy > Restart service**. El panel mostró la confirmación: “Your server has successfully restarted”.

Después se consultaron de nuevo el detalle y el historial de la solicitud 61, creada por la colección Postman pública. Ambas respuestas coincidieron con las guardadas antes del reinicio; la vista Thymeleaf respondió 200.

También se repitió el POST original con la misma Idempotency-Key: respondió 200 y el mismo ID, sin incrementar el total de solicitudes (61 antes y 61 después).

Los JSON completos y sus fechas UTC están en `04_Pruebas/Persistencia_antes_reinicio.json`, `Persistencia_despues_reinicio.json` e `Idempotencia_tras_reinicio.json`. La captura del panel identifica servicio, commit y URL pública, sin secretos.
