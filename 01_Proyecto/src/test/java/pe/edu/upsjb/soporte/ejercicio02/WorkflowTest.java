package pe.edu.upsjb.soporte.ejercicio02;

import static org.junit.jupiter.api.Assertions.*;

import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;

class WorkflowTest {
  List<Workflow.Evento> eventos;
  Workflow flow;
  Workflow.Contexto contexto;

  @BeforeEach
  void setup() {
    eventos = new ArrayList<>();
    flow =
        new Workflow(
            eventos::add, Clock.fixed(Instant.parse("2026-12-12T15:00:00Z"), ZoneOffset.UTC));
    contexto = new Workflow.Contexto(1L, Estado.REGISTRADA, null, "cliente@example.com", 0);
  }

  void pasar(Estado e, Long tecnico, String motivo, String diagnostico, String observacion) {
    var c =
        flow.ejecutar(contexto, new Workflow.Orden(e, tecnico, motivo, diagnostico, observacion));
    contexto =
        new Workflow.Contexto(
            1L, c.destino(), c.tecnico(), contexto.correo(), contexto.version() + 1);
  }

  void asignar() {
    pasar(Estado.ASIGNADA, 2L, null, null, null);
  }

  void iniciar() {
    asignar();
    pasar(Estado.EN_ATENCION, null, null, null, null);
  }

  void rechazado(Estado e, Long tecnico, String motivo, String diagnostico, String obs) {
    int antes = eventos.size();
    var original = contexto;
    assertThrows(RuntimeException.class, () -> pasar(e, tecnico, motivo, diagnostico, obs));
    assertEquals(antes, eventos.size());
    assertEquals(original, contexto);
  }

  @Test
  void flujoCompleto() {
    iniciar();
    pasar(Estado.RESUELTA, null, null, "Diagnóstico satisfactorio", null);
    assertEquals(Estado.RESUELTA, contexto.estado());
    assertEquals(3, eventos.size());
    assertEquals(3, eventos.stream().map(Workflow.Evento::id).distinct().count());
    var e = eventos.getFirst();
    assertEquals(Estado.REGISTRADA, e.anterior());
    assertEquals(Estado.ASIGNADA, e.nuevo());
    assertEquals(1L, e.solicitud());
    assertEquals(Instant.parse("2026-12-12T15:00:00Z"), e.fecha());
  }

  @Test
  void esperaReanudacion() {
    iniciar();
    pasar(Estado.EN_ESPERA, null, "Repuesto pendiente", null, null);
    pasar(Estado.EN_ATENCION, null, null, null, "Llegó repuesto");
    assertEquals(2L, contexto.tecnico());
    assertEquals(4, eventos.size());
  }

  @Test
  void cancelacionValida() {
    pasar(Estado.CANCELADA, null, "Cliente solicita cancelación", null, null);
    assertEquals(1, eventos.size());
  }

  @Test
  void cancelarAsignada() {
    asignar();
    pasar(Estado.CANCELADA, null, "Sin disponibilidad", null, null);
    assertEquals(Estado.CANCELADA, contexto.estado());
  }

  @Test
  void resolucionSinDiagnostico() {
    iniciar();
    rechazado(Estado.RESUELTA, null, null, "  ", null);
  }

  @Test
  void asignacionSinTecnico() {
    rechazado(Estado.ASIGNADA, null, null, null, null);
  }

  @Test
  void saltoInvalido() {
    rechazado(Estado.RESUELTA, null, null, "Diagnóstico", null);
  }

  @Test
  void repeticion() {
    asignar();
    rechazado(Estado.ASIGNADA, 2L, null, null, null);
  }

  @Test
  void terminalResuelta() {
    iniciar();
    pasar(Estado.RESUELTA, null, null, "OK", null);
    rechazado(Estado.EN_ATENCION, null, null, null, null);
    rechazado(Estado.RESUELTA, null, null, "OK", null);
  }

  @Test
  void terminalCancelada() {
    pasar(Estado.CANCELADA, null, "Motivo", null, null);
    rechazado(Estado.ASIGNADA, 2L, null, null, null);
  }

  @Test
  void cancelacionSinMotivo() {
    rechazado(Estado.CANCELADA, null, " ", null, null);
  }

  @Test
  void esperaSinMotivo() {
    iniciar();
    rechazado(Estado.EN_ESPERA, null, null, null, null);
  }

  @Test
  void reanudarSinObservacion() {
    iniciar();
    pasar(Estado.EN_ESPERA, null, "Motivo", null, null);
    rechazado(Estado.EN_ATENCION, null, null, null, " ");
  }

  @Test
  void asignadaSinTecnicoEnContexto() {
    contexto = new Workflow.Contexto(1L, Estado.ASIGNADA, null, "a@example.com", 0);
    rechazado(Estado.EN_ATENCION, null, null, null, null);
  }
}
