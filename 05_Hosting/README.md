# Hosting de la pregunta 4

Web HTTPS: https://olenka-ef-soporte.onrender.com  
API: https://olenka-ef-soporte.onrender.com/api  
Repositorio público: https://github.com/Olenka1881/examen-final-arquitectura-software-2026  
Servicio Render: https://dashboard.render.com/web/srv-dceqcuek1f9s73b5ogug  
Blueprint: https://dashboard.render.com/blueprint/exs-dceqchl9el5s73bjack0  
PostgreSQL: olenka-ef-db, versión 17, región Oregon, externo al contenedor web.

## Reproducir

1. Copiar el repositorio accesible al docente.
2. Render > New > Blueprint > Public Git Repository > pegar la URL del repositorio.
3. Mantener rama main y render.yaml. Revisar que ambos planes sean free.
4. Deploy Blueprint crea PostgreSQL y servicio Docker con rootDir 01_Proyecto.
5. Variables de base se obtienen mediante fromDatabase; PORT lo proporciona Render.
6. Esperar Live y probar /actuator/health, web y API. Flyway crea el esquema y la semilla corre solo en base vacía.
7. Para desplegar cambios desde este repositorio público sin proveedor Git conectado: Manual Deploy > Deploy latest commit.

No copiar credenciales a documentos, código, capturas o ZIP.
La base sobrevive al reinicio/redeploy del servicio porque es un recurso separado. No confundir persistencia entre reinicios con retención permanente del plan gratuito: caduca en 30 días.

## Evidencias

JUnit en GitHub Actions: https://github.com/Olenka1881/examen-final-arquitectura-software-2026/actions  
Postman público: ejecutado; resultados en 04_Pruebas/Newman_produccion.*.
Reinicio: confirmado con comparación de ID, código, costo, estado, versión e historial; ver JSON en 04_Pruebas.

Fuentes oficiales consultadas el 12/12/2026:
- https://render.com/docs/free
- https://render.com/docs/blueprint-spec
- https://render.com/hosting/java
- https://docs.spring.io/spring-framework/reference/data-access/transaction/event.html
- https://www.postgresql.org/docs/17/explicit-locking.html
