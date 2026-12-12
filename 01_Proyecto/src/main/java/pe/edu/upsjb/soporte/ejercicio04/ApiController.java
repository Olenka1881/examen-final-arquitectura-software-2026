package pe.edu.upsjb.soporte.ejercicio04;

import static pe.edu.upsjb.soporte.shared.Dtos.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import pe.edu.upsjb.soporte.ejercicio01.*;
import pe.edu.upsjb.soporte.ejercicio02.*;
import pe.edu.upsjb.soporte.ejercicio03.service.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {
  private final CatalogoService catalogos;
  private final SolicitudService solicitudes;
  private final DashboardService dashboard;
  private final IdempotenciaService idempotencia;

  @GetMapping("/clientes")
  Object clientes() {
    return catalogos.clientes();
  }

  @PostMapping("/clientes")
  ResponseEntity<?> cliente(@Valid @RequestBody ClienteInput d) {
    var r = catalogos.guardarCliente(null, d);
    return ResponseEntity.created(java.net.URI.create("/api/clientes/" + r.id())).body(r);
  }

  @GetMapping("/clientes/{id}")
  Object cliente(@PathVariable Long id) {
    return pe.edu.upsjb.soporte.shared.Dtos.view(catalogos.cliente(id));
  }

  @PutMapping("/clientes/{id}")
  Object cliente(@PathVariable Long id, @Valid @RequestBody ClienteInput d) {
    return catalogos.guardarCliente(id, d);
  }

  @DeleteMapping("/clientes/{id}")
  Object eliminarCliente(@PathVariable Long id) {
    catalogos.eliminarCliente(id);
    return java.util.Map.of("mensaje", "Cliente eliminado");
  }

  @GetMapping("/tecnicos")
  Object tecnicos() {
    return catalogos.tecnicos();
  }

  @PostMapping("/tecnicos")
  ResponseEntity<?> tecnico(@Valid @RequestBody TecnicoInput d) {
    var r = catalogos.guardarTecnico(null, d);
    return ResponseEntity.status(201).body(r);
  }

  @PutMapping("/tecnicos/{id}")
  Object tecnico(@PathVariable Long id, @Valid @RequestBody TecnicoInput d) {
    return catalogos.guardarTecnico(id, d);
  }

  @DeleteMapping("/tecnicos/{id}")
  Object eliminarTecnico(@PathVariable Long id) {
    catalogos.eliminarTecnico(id);
    return java.util.Map.of("mensaje", "Técnico eliminado");
  }

  @GetMapping("/solicitudes")
  Object buscar(
      @RequestParam(required = false) Estado estado,
      @RequestParam(required = false) Prioridad prioridad,
      @RequestParam(required = false) Long tecnicoId,
      @RequestParam(required = false) Long clienteId,
      @RequestParam(required = false) LocalDate desde,
      @RequestParam(required = false) LocalDate hasta,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size) {
    return solicitudes.buscar(estado, prioridad, tecnicoId, clienteId, desde, hasta, page, size);
  }

  @GetMapping("/solicitudes/{id}")
  Object detalle(@PathVariable Long id) {
    return solicitudes.detalle(id);
  }

  @PostMapping("/solicitudes")
  ResponseEntity<?> crear(
      @RequestHeader(value = "Idempotency-Key", required = false) String clave,
      @Valid @RequestBody CrearSolicitud d) {
    var r = idempotencia.crear(clave, d);
    return ResponseEntity.status(r.creada() ? 201 : 200).body(r.solicitud());
  }

  @PatchMapping("/solicitudes/{id}/estado")
  Object estado(@PathVariable Long id, @Valid @RequestBody Transicion d) {
    return solicitudes.transicionar(id, d);
  }

  @GetMapping("/solicitudes/{id}/historial")
  Object historial(@PathVariable Long id) {
    return solicitudes.historial(id);
  }

  @GetMapping("/dashboard")
  Object dashboard() {
    return dashboard.resumen();
  }
}
