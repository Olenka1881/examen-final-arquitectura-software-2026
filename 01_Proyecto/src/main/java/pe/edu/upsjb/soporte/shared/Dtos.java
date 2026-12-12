package pe.edu.upsjb.soporte.shared;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import pe.edu.upsjb.soporte.ejercicio01.*;
import pe.edu.upsjb.soporte.ejercicio02.Estado;
import pe.edu.upsjb.soporte.ejercicio03.entity.*;

public final class Dtos {
  private Dtos() {}

  public record ClienteInput(
      @NotBlank @Size(max = 100) String nombre,
      @NotBlank @Pattern(regexp = "[A-Za-z0-9-]{5,30}") String documento,
      @NotBlank @Email @Size(max = 150) String correo,
      @NotNull Cliente.TipoCliente tipo) {}

  public record TecnicoInput(
      @NotBlank @Size(max = 100) String nombre,
      @NotNull Tecnico.Especialidad especialidad,
      @NotNull Boolean activo) {}

  public record CrearSolicitud(
      @NotNull @Positive Long clienteId,
      @NotNull TipoServicio tipo,
      @Min(1) @Max(10) int equipos,
      @NotNull Prioridad prioridad) {}

  public record Transicion(
      @NotNull Estado destino,
      @NotNull @PositiveOrZero Long version,
      Long tecnicoId,
      @Size(max = 500) String motivo,
      @Size(max = 500) String diagnostico,
      @Size(max = 500) String observacion) {}

  public record SolicitudView(
      Long id,
      String codigo,
      Long clienteId,
      String cliente,
      Long tecnicoId,
      String tecnico,
      TipoServicio tipo,
      int equipos,
      Prioridad prioridad,
      BigDecimal costoTotal,
      Estado estado,
      Instant fechaRegistro,
      long version,
      Calculadora.Desglose desglose) {}

  public record ClienteView(
      Long id, String nombre, String documento, String correo, Cliente.TipoCliente tipo) {}

  public record TecnicoView(
      Long id, String nombre, Tecnico.Especialidad especialidad, boolean activo) {}

  public record HistorialView(
      UUID id,
      Long solicitudId,
      Estado estadoAnterior,
      Estado estadoNuevo,
      String detalle,
      Instant fechaCambio,
      long version) {}

  public record Pagina<T>(
      List<T> content, int number, int size, long totalElements, int totalPages) {}

  public record Carga(Long tecnicoId, String tecnico, long solicitudes) {}

  public record Dashboard(
      long total,
      Map<Estado, Long> porEstado,
      long urgentesCriticasAbiertas,
      BigDecimal ingresosResueltas,
      List<Carga> cargaPorTecnico) {}

  public static ClienteView view(Cliente c) {
    return new ClienteView(c.getId(), c.getNombre(), c.getDocumento(), c.getCorreo(), c.getTipo());
  }

  public static TecnicoView view(Tecnico t) {
    return new TecnicoView(t.getId(), t.getNombre(), t.getEspecialidad(), t.isActivo());
  }
}
