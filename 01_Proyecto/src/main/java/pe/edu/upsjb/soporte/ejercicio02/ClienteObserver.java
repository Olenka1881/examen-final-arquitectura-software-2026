package pe.edu.upsjb.soporte.ejercicio02;

import lombok.RequiredArgsConstructor;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Observer de cliente: el Adapter solo se invoca después de confirmar la transacción. */
@Component
@RequiredArgsConstructor
public class ClienteObserver {
  private final Notificador notificador;

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void notificar(Workflow.Evento evento) {
    try {
      notificador.notificar(
          evento.correo(),
          "Solicitud "
              + evento.solicitud()
              + ": "
              + evento.anterior()
              + " → "
              + evento.nuevo()
              + " | evento "
              + evento.id());
    } catch (RuntimeException ex) {
      LoggerFactory.getLogger(getClass())
          .error("Falló notificación simulada, evento {}", evento.id(), ex);
    }
  }
}
