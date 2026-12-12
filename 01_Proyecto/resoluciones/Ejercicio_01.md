# Ejercicio 1 - Refactorización y reglas de negocio

## Seis defectos del código original

1. Nombres `Gestion`, `proc`, `t`, `c`, `u`, `x` sin significado: aumentan el costo de revisión y favorecen errores en cambios.
2. Duplicación de las ramas SOFTWARE y HARDWARE: viola DRY y corresponde a **Duplications (STUPID)**. Corregir una rama sin la otra produce resultados diferentes para una misma regla.
3. `double` para dinero: puede introducir error binario y no expresa HALF_UP ni una escala final. Se usa `BigDecimal` creado desde cadenas o enteros.
4. Cálculo unido a `System.out.println`: mezcla presentación y negocio, **Tight coupling y Untestability (STUPID)**. Obliga a capturar salida y evita reutilización limpia en MVC/API.
5. Tipo como `String`, prioridad como booleano y ausencia de validación: no representa prioridad crítica; tipo nulo lanza NPE, desconocido devuelve cero y cantidades inválidas se aceptan. Se reemplazan por enums, DTO y validación explícita.
6. Orden incorrecto: descuenta sobre urgencia y muestra el total antes del descuento corporativo. Devuelve un valor distinto al presentado. El nuevo cálculo aplica descuentos solo a tarifa por equipos y añade el recargo al final.

## Implementación y desglose

Paquete `pe.edu.upsjb.soporte.ejercicio01`: `TipoServicio`, `Prioridad`, `Calculadora` y `Calculadora.Desglose`.
`calcular` valida el dominio, obtiene la tarifa, calcula descuentos sin redondeos intermedios y devuelve tarifaEquipos, descuentoVolumen, descuentoCorporativo, recargoUrgencia y total.
La presentación de importes está en Thymeleaf/DTO JSON. La validación de rangos también está en el servidor y en CHECK de PostgreSQL.

Fórmula: B = tarifa × equipos; V = B × tasaVolumen; C = (B - V) × 0.05 si corporativo; T = round_HALF_UP(B - V - C + urgencia, 2).
Volumen: 1-2 = 0%; 3-5 = 10%; 6-10 = 15%. Urgencia por solicitud: 0, 30 o 70.

Ejemplo independiente: HARDWARE, 10 equipos, corporativo, CRITICA: 1000 - 150 - 42.50 + 70 = S/ 877.50.
SOFTWARE, 3 equipos, corporativo, URGENTE: 180 - 18 - 8.10 + 30 = S/ 183.90.

## Pruebas

`CalculadoraTest`: 14 ejecuciones JUnit. SOFTWARE normal regular para cantidades 1, 3, 5, 6, 10: S/ 60.00, 162.00, 270.00, 306.00, 510.00.
Rechazos: cantidades 0/11, tipo inválido, tipo nulo y prioridad nula. Además: corporativa crítica, urgencia sin descuento, 2 equipos sin volumen y escala final de 2 decimales.
Los esperados se escribieron como constantes calculadas con la fórmula, sin usar la calculadora para construir el oráculo.
