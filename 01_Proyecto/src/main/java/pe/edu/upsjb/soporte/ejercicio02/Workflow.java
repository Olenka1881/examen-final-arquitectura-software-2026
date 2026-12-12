package pe.edu.upsjb.soporte.ejercicio02;

import java.time.*;
import java.util.*;
import java.util.function.Consumer;
import pe.edu.upsjb.soporte.shared.BusinessException;

/**
 * State: cada clase concreta valida sus destinos y datos. No existe switch central de transiciones.
 */
public class Workflow {
  public record Contexto(Long id, Estado estado, Long tecnico, String correo, long version) {}

  public record Orden(
      Estado destino, Long tecnico, String motivo, String diagnostico, String observacion) {}

  public record Cambio(Estado destino, Long tecnico, String detalle) {}

  public record Evento(
      UUID id,
      Long solicitud,
      Estado anterior,
      Estado nuevo,
      String detalle,
      Instant fecha,
      String correo,
      long version) {}

  public interface EstadoSolicitud {
    Cambio pasar(Contexto contexto, Orden orden);
  }

  private final Map<Estado, EstadoSolicitud> estados =
      Map.of(
          Estado.REGISTRADA,
          new Registrada(),
          Estado.ASIGNADA,
          new Asignada(),
          Estado.EN_ATENCION,
          new EnAtencion(),
          Estado.EN_ESPERA,
          new EnEspera(),
          Estado.RESUELTA,
          new Terminal(),
          Estado.CANCELADA,
          new Terminal());
  private final Consumer<Evento> publisher;
  private final Clock clock;

  public Workflow(Consumer<Evento> publisher, Clock clock) {
    this.publisher = publisher;
    this.clock = clock;
  }

  public Cambio ejecutar(Contexto contexto, Orden orden) {
    if (orden == null || orden.destino() == null)
      throw BusinessException.invalid("Estado destino obligatorio");
    Cambio cambio = estados.get(contexto.estado()).pasar(contexto, orden);
    publisher.accept(
        new Evento(
            UUID.randomUUID(),
            contexto.id(),
            contexto.estado(),
            cambio.destino(),
            cambio.detalle(),
            clock.instant(),
            contexto.correo(),
            contexto.version() + 1));
    return cambio;
  }

  private static void requerido(String valor, String nombre) {
    if (valor == null || valor.isBlank()) throw BusinessException.conflict(nombre + " obligatorio");
  }

  private static Cambio cancelar(Contexto c, Orden o) {
    requerido(o.motivo(), "Motivo");
    return new Cambio(Estado.CANCELADA, c.tecnico(), o.motivo().trim());
  }

  private static BusinessException rechazo() {
    return BusinessException.conflict("Transición no permitida desde el estado actual");
  }

  public static final class Registrada implements EstadoSolicitud {
    public Cambio pasar(Contexto c, Orden o) {
      if (o.destino() == Estado.CANCELADA) return cancelar(c, o);
      if (o.destino() != Estado.ASIGNADA) throw rechazo();
      if (o.tecnico() == null) throw BusinessException.conflict("Técnico obligatorio");
      return new Cambio(Estado.ASIGNADA, o.tecnico(), "Técnico asignado: " + o.tecnico());
    }
  }

  public static final class Asignada implements EstadoSolicitud {
    public Cambio pasar(Contexto c, Orden o) {
      if (o.destino() == Estado.CANCELADA) return cancelar(c, o);
      if (o.destino() != Estado.EN_ATENCION) throw rechazo();
      if (c.tecnico() == null) throw BusinessException.conflict("Se requiere técnico asignado");
      return new Cambio(Estado.EN_ATENCION, c.tecnico(), "Inicio de atención");
    }
  }

  public static final class EnAtencion implements EstadoSolicitud {
    public Cambio pasar(Contexto c, Orden o) {
      if (o.destino() == Estado.RESUELTA) {
        requerido(o.diagnostico(), "Diagnóstico");
        return new Cambio(Estado.RESUELTA, c.tecnico(), o.diagnostico().trim());
      }
      if (o.destino() == Estado.EN_ESPERA) {
        requerido(o.motivo(), "Motivo");
        return new Cambio(Estado.EN_ESPERA, c.tecnico(), o.motivo().trim());
      }
      throw rechazo();
    }
  }

  public static final class EnEspera implements EstadoSolicitud {
    public Cambio pasar(Contexto c, Orden o) {
      if (o.destino() != Estado.EN_ATENCION) throw rechazo();
      requerido(o.observacion(), "Observación de reanudación");
      return new Cambio(Estado.EN_ATENCION, c.tecnico(), o.observacion().trim());
    }
  }

  public static final class Terminal implements EstadoSolicitud {
    public Cambio pasar(Contexto c, Orden o) {
      throw rechazo();
    }
  }
}
