package pe.edu.upsjb.soporte.ejercicio03.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.*;
import pe.edu.upsjb.soporte.ejercicio01.*;
import pe.edu.upsjb.soporte.ejercicio02.Estado;

@Entity
@Table(name = "solicitudes")
@Getter
@Setter
@NoArgsConstructor
public class Solicitud {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 45)
  private String codigo;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "cliente_id", nullable = false)
  private Cliente cliente;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "tecnico_id")
  private Tecnico tecnico;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private TipoServicio tipo;

  @Column(nullable = false)
  private int equipos;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private Prioridad prioridad;

  @Column(nullable = false, precision = 12, scale = 2)
  private BigDecimal costoTotal;

  @Column(nullable = false)
  private boolean corporativoAplicado;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private Estado estado;

  @Column(nullable = false)
  private Instant fechaRegistro;

  @Version
  @Column(nullable = false)
  private Long version;
}
