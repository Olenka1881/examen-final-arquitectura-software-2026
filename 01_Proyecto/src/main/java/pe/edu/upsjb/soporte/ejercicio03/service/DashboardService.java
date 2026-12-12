package pe.edu.upsjb.soporte.ejercicio03.service;

import static pe.edu.upsjb.soporte.shared.Dtos.*;

import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upsjb.soporte.ejercicio01.Prioridad;
import pe.edu.upsjb.soporte.ejercicio02.Estado;
import pe.edu.upsjb.soporte.ejercicio03.repository.*;

@Service
@RequiredArgsConstructor
public class DashboardService {
  private final SolicitudRepository solicitudes;
  private final TecnicoRepository tecnicos;

  @Transactional(
      readOnly = true,
      isolation = org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
  public Dashboard resumen() {
    Map<Estado, Long> estados = new LinkedHashMap<>();
    for (Estado e : Estado.values()) estados.put(e, solicitudes.countByEstado(e));
    var carga =
        tecnicos.findAllByOrderByNombreAsc().stream()
            .map(
                t ->
                    new Carga(
                        t.getId(),
                        t.getNombre(),
                        solicitudes.countByTecnicoIdAndEstadoIn(
                            t.getId(),
                            List.of(Estado.ASIGNADA, Estado.EN_ATENCION, Estado.EN_ESPERA))))
            .toList();
    return new Dashboard(
        solicitudes.count(),
        estados,
        solicitudes.countByPrioridadInAndEstadoNotIn(
            List.of(Prioridad.URGENTE, Prioridad.CRITICA),
            List.of(Estado.RESUELTA, Estado.CANCELADA)),
        solicitudes.ingresos(Estado.RESUELTA),
        carga);
  }
}
