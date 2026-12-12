package pe.edu.upsjb.soporte.ejercicio02;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.*;
import lombok.RequiredArgsConstructor;
import pe.edu.upsjb.soporte.ejercicio03.entity.*;
import pe.edu.upsjb.soporte.ejercicio03.repository.*;
/** Dos Observer independientes. Auditoría se une a la transacción; aviso solo tras commit. */
@Component @RequiredArgsConstructor
public class Observadores {
 private final HistorialRepository historial;private final SolicitudRepository solicitudes;private final Notificador notificador;
 @TransactionalEventListener(phase=TransactionPhase.BEFORE_COMMIT)
 public void auditar(Workflow.Evento e){
  HistorialEstado h=new HistorialEstado();h.setId(e.id());h.setSolicitud(solicitudes.getReferenceById(e.solicitud()));
  h.setEstadoAnterior(e.anterior());h.setEstadoNuevo(e.nuevo());h.setDetalle(e.detalle());h.setFechaCambio(e.fecha());h.setVersionResultante(e.version());
  historial.saveAndFlush(h);
 }
 @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT)
 public void notificar(Workflow.Evento e){
  try{notificador.notificar(e.correo(),"Solicitud "+e.solicitud()+": "+e.anterior()+" → "+e.nuevo()+" | evento "+e.id());}
  catch(RuntimeException ex){org.slf4j.LoggerFactory.getLogger(getClass()).error("Falló notificación simulada, evento {}",e.id(),ex);}
 }
}
