package pe.edu.upsjb.soporte.ejercicio04;

import jakarta.persistence.*;
import lombok.*;
import pe.edu.upsjb.soporte.ejercicio03.entity.Solicitud;

@Entity
@Table(name = "idempotencias")
@Getter
@Setter
@NoArgsConstructor
public class Idempotencia {
  @Id
  @Column(length = 120)
  private String clave;

  @Column(nullable = false, length = 64)
  private String huella;

  @OneToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "solicitud_id", nullable = false, unique = true)
  private Solicitud solicitud;
}
