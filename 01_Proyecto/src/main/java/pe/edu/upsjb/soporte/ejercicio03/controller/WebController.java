package pe.edu.upsjb.soporte.ejercicio03.controller;

import static pe.edu.upsjb.soporte.shared.Dtos.*;

import jakarta.validation.Valid;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.upsjb.soporte.ejercicio01.*;
import pe.edu.upsjb.soporte.ejercicio02.*;
import pe.edu.upsjb.soporte.ejercicio03.entity.*;
import pe.edu.upsjb.soporte.ejercicio03.service.*;
import pe.edu.upsjb.soporte.ejercicio04.IdempotenciaService;

@Controller
@RequiredArgsConstructor
public class WebController {
  private final CatalogoService catalogos;
  private final SolicitudService solicitudes;
  private final DashboardService dashboard;
  private final IdempotenciaService idempotencia;

  @ModelAttribute
  void referencias(Model m) {
    m.addAttribute("estados", Estado.values());
    m.addAttribute("prioridades", Prioridad.values());
    m.addAttribute("tipos", TipoServicio.values());
    m.addAttribute("tiposCliente", Cliente.TipoCliente.values());
    m.addAttribute("especialidades", Tecnico.Especialidad.values());
  }

  @GetMapping("/")
  String dashboard(Model m) {
    m.addAttribute("d", dashboard.resumen());
    return "dashboard";
  }

  @GetMapping("/clientes")
  String clientes(Model m) {
    m.addAttribute("clientes", catalogos.clientes());
    return "clientes";
  }

  @PostMapping("/clientes")
  String guardarCliente(
      @RequestParam(required = false) Long id,
      @Valid @ModelAttribute ClienteInput d,
      RedirectAttributes r) {
    catalogos.guardarCliente(id, d);
    r.addFlashAttribute("mensaje", "Cliente guardado");
    return "redirect:/clientes";
  }

  @PostMapping("/clientes/{id}/eliminar")
  String eliminarCliente(@PathVariable Long id) {
    catalogos.eliminarCliente(id);
    return "redirect:/clientes";
  }

  @GetMapping("/tecnicos")
  String tecnicos(Model m) {
    m.addAttribute("tecnicos", catalogos.tecnicos());
    return "tecnicos";
  }

  @PostMapping("/tecnicos")
  String guardarTecnico(
      @RequestParam(required = false) Long id, @Valid @ModelAttribute TecnicoInput d) {
    catalogos.guardarTecnico(id, d);
    return "redirect:/tecnicos";
  }

  @PostMapping("/tecnicos/{id}/eliminar")
  String eliminarTecnico(@PathVariable Long id) {
    catalogos.eliminarTecnico(id);
    return "redirect:/tecnicos";
  }

  @GetMapping("/solicitudes")
  String buscar(
      Model m,
      @RequestParam(required = false) Estado estado,
      @RequestParam(required = false) Prioridad prioridad,
      @RequestParam(required = false) Long tecnicoId,
      @RequestParam(required = false) Long clienteId,
      @RequestParam(required = false) LocalDate desde,
      @RequestParam(required = false) LocalDate hasta,
      @RequestParam(defaultValue = "0") int page) {
    m.addAttribute(
        "p", solicitudes.buscar(estado, prioridad, tecnicoId, clienteId, desde, hasta, page, 10));
    m.addAttribute("clientes", catalogos.clientes());
    m.addAttribute("tecnicos", catalogos.tecnicos());
    m.addAttribute("estado", estado);
    m.addAttribute("prioridad", prioridad);
    m.addAttribute("tecnicoId", tecnicoId);
    m.addAttribute("clienteId", clienteId);
    m.addAttribute("desde", desde);
    m.addAttribute("hasta", hasta);
    return "solicitudes";
  }

  @GetMapping("/solicitudes/nueva")
  String nueva(Model m) {
    m.addAttribute("clientes", catalogos.clientes());
    m.addAttribute("clave", java.util.UUID.randomUUID().toString());
    return "nueva";
  }

  @PostMapping("/solicitudes")
  String crear(@RequestParam String clave, @Valid @ModelAttribute CrearSolicitud d) {
    return "redirect:/solicitudes/" + idempotencia.crear(clave, d).solicitud().id();
  }

  @GetMapping("/solicitudes/{id}")
  String detalle(@PathVariable Long id, Model m) {
    m.addAttribute("s", solicitudes.detalle(id));
    m.addAttribute("historial", solicitudes.historial(id));
    m.addAttribute("tecnicos", catalogos.tecnicos());
    return "detalle";
  }

  @PostMapping("/solicitudes/{id}/estado")
  String estado(@PathVariable Long id, @Valid @ModelAttribute Transicion d) {
    solicitudes.transicionar(id, d);
    return "redirect:/solicitudes/" + id;
  }
}
