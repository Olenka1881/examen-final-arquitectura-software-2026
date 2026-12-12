package pe.edu.upsjb.soporte.ejercicio03.service;

import static pe.edu.upsjb.soporte.shared.Dtos.*;

import jakarta.persistence.criteria.Predicate;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upsjb.soporte.ejercicio01.*;
import pe.edu.upsjb.soporte.ejercicio02.*;
import pe.edu.upsjb.soporte.ejercicio03.entity.*;
import pe.edu.upsjb.soporte.ejercicio03.repository.*;
import pe.edu.upsjb.soporte.shared.*;

@Service
@RequiredArgsConstructor
@Transactional
public class SolicitudService {
  private final SolicitudRepository solicitudes;
  private final HistorialRepository historial;
  private final CatalogoService catalogos;
  private final Calculadora calculadora;
  private final ApplicationEventPublisher publisher;
  private final Clock clock;

  public Solicitud obtener(Long id) {
    return solicitudes
        .findById(id)
        .orElseThrow(() -> BusinessException.missing("Solicitud inexistente"));
  }

  public SolicitudView view(Solicitud s) {
    return new SolicitudView(
        s.getId(),
        s.getCodigo(),
        s.getCliente().getId(),
        s.getCliente().getNombre(),
        s.getTecnico() == null ? null : s.getTecnico().getId(),
        s.getTecnico() == null ? null : s.getTecnico().getNombre(),
        s.getTipo(),
        s.getEquipos(),
        s.getPrioridad(),
        s.getCostoTotal(),
        s.getEstado(),
        s.getFechaRegistro(),
        s.getVersion(),
        calculadora.calcular(
            s.getTipo(), s.getEquipos(), s.getPrioridad(), s.isCorporativoAplicado()));
  }

  @Transactional(readOnly = true)
  public SolicitudView detalle(Long id) {
    return view(obtener(id));
  }

  public SolicitudView crear(CrearSolicitud d) {
    Cliente c = catalogos.cliente(d.clienteId());
    boolean corp = c.getTipo() == Cliente.TipoCliente.CORPORATIVO;
    var desglose = calculadora.calcular(d.tipo(), d.equipos(), d.prioridad(), corp);
    Solicitud s = new Solicitud();
    s.setCodigo("SOL-" + UUID.randomUUID());
    s.setCliente(c);
    s.setTipo(d.tipo());
    s.setEquipos(d.equipos());
    s.setPrioridad(d.prioridad());
    s.setCorporativoAplicado(corp);
    s.setCostoTotal(desglose.total());
    s.setEstado(Estado.REGISTRADA);
    s.setFechaRegistro(clock.instant());
    solicitudes.saveAndFlush(s);
    HistorialEstado h = new HistorialEstado();
    h.setId(UUID.randomUUID());
    h.setSolicitud(s);
    h.setEstadoNuevo(Estado.REGISTRADA);
    h.setDetalle("Registro inicial");
    h.setFechaCambio(s.getFechaRegistro());
    h.setVersionResultante(0);
    historial.saveAndFlush(h);
    return view(s);
  }

  public SolicitudView transicionar(Long id, Transicion d) {
    Solicitud s = obtener(id);
    if (!Objects.equals(d.version(), s.getVersion()))
      throw BusinessException.conflict("Versión obsoleta; vuelva a cargar el detalle");
    Tecnico asignado = s.getTecnico();
    if (d.destino() == Estado.ASIGNADA && d.tecnicoId() != null) {
      asignado = catalogos.tecnico(d.tecnicoId());
      if (!asignado.isActivo() || !asignado.getEspecialidad().compatible(s.getTipo()))
        throw BusinessException.conflict("Técnico inactivo o incompatible");
    }
    Workflow flow = new Workflow(publisher::publishEvent, clock);
    var cambio =
        flow.ejecutar(
            new Workflow.Contexto(
                s.getId(),
                s.getEstado(),
                s.getTecnico() == null ? null : s.getTecnico().getId(),
                s.getCliente().getCorreo(),
                s.getVersion()),
            new Workflow.Orden(
                d.destino(), d.tecnicoId(), d.motivo(), d.diagnostico(), d.observacion()));
    s.setEstado(cambio.destino());
    if (d.destino() == Estado.ASIGNADA) s.setTecnico(asignado);
    solicitudes.flush();
    return view(s);
  }

  @Transactional(readOnly = true)
  public List<HistorialView> historial(Long id) {
    obtener(id);
    return historial.findBySolicitudIdOrderByFechaCambioAscVersionResultanteAsc(id).stream()
        .map(
            h ->
                new HistorialView(
                    h.getId(),
                    id,
                    h.getEstadoAnterior(),
                    h.getEstadoNuevo(),
                    h.getDetalle(),
                    h.getFechaCambio(),
                    h.getVersionResultante()))
        .toList();
  }

  @Transactional(readOnly = true)
  public Pagina<SolicitudView> buscar(
      Estado estado,
      Prioridad prioridad,
      Long tecnico,
      Long cliente,
      LocalDate desde,
      LocalDate hasta,
      int page,
      int size) {
    if (page < 0 || size < 1 || size > 100)
      throw BusinessException.invalid("page >= 0; size entre 1 y 100");
    if (desde != null && hasta != null && desde.isAfter(hasta))
      throw BusinessException.invalid("Rango de fechas inválido");
    ZoneId lima = ZoneId.of("America/Lima");
    Specification<Solicitud> spec =
        (root, q, cb) -> {
          List<Predicate> p = new ArrayList<>();
          if (estado != null) p.add(cb.equal(root.get("estado"), estado));
          if (prioridad != null) p.add(cb.equal(root.get("prioridad"), prioridad));
          if (tecnico != null) p.add(cb.equal(root.get("tecnico").get("id"), tecnico));
          if (cliente != null) p.add(cb.equal(root.get("cliente").get("id"), cliente));
          if (desde != null)
            p.add(
                cb.greaterThanOrEqualTo(
                    root.get("fechaRegistro"), desde.atStartOfDay(lima).toInstant()));
          if (hasta != null)
            p.add(
                cb.lessThan(
                    root.get("fechaRegistro"), hasta.plusDays(1).atStartOfDay(lima).toInstant()));
          return cb.and(p.toArray(Predicate[]::new));
        };
    Page<Solicitud> result =
        solicitudes.findAll(
            spec,
            PageRequest.of(
                page, size, Sort.by(Sort.Order.desc("fechaRegistro"), Sort.Order.desc("id"))));
    return new Pagina<>(
        result.getContent().stream().map(this::view).toList(),
        page,
        size,
        result.getTotalElements(),
        result.getTotalPages());
  }
}
