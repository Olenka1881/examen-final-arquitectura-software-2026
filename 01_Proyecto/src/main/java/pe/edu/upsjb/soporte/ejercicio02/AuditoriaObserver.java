package pe.edu.upsjb.soporte.ejercicio02;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import pe.edu.upsjb.soporte.ejercicio03.entity.HistorialEstado;
import pe.edu.upsjb.soporte.ejercicio03.repository.HistorialRepository;
import pe.edu.upsjb.soporte.ejercicio03.repository.SolicitudRepository;

/** Observer de auditoría: se ejecuta en la misma transacción que cambia el estado. */
@Component
@RequiredArgsConstructor
public class AuditoriaObserver {
  private final HistorialRepository historial;
  private final SolicitudRepository solicitudes;

  @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
  public void auditar(Workflow.Evento evento) {
    HistorialEstado h = new HistorialEstado();
    h.setId(evento.id());
    h.setSolicitud(solicitudes.getReferenceById(evento.solicitud()));
    h.setEstadoAnterior(evento.anterior());
    h.setEstadoNuevo(evento.nuevo());
    h.setDetalle(evento.detalle());
    h.setFechaCambio(evento.fecha());
    h.setVersionResultante(evento.version());
    historial.saveAndFlush(h);
  }
}
