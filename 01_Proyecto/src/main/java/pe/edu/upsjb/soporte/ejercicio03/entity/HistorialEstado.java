package pe.edu.upsjb.soporte.ejercicio03.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import lombok.*;
import pe.edu.upsjb.soporte.ejercicio02.Estado;

@Entity
@Table(
    name = "historial_estados",
    uniqueConstraints = @UniqueConstraint(columnNames = {"solicitud_id", "version_resultante"}))
@Getter
@Setter
@NoArgsConstructor
public class HistorialEstado {
  @Id private UUID id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "solicitud_id", nullable = false)
  private Solicitud solicitud;

  @Enumerated(EnumType.STRING)
  @Column(length = 20)
  private Estado estadoAnterior;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private Estado estadoNuevo;

  @Column(nullable = false, length = 500)
  private String detalle;

  @Column(nullable = false)
  private Instant fechaCambio;

  @Column(name = "version_resultante", nullable = false)
  private long versionResultante;
}
