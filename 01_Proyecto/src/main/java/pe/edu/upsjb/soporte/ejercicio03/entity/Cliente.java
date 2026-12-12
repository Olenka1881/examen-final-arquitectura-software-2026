package pe.edu.upsjb.soporte.ejercicio03.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "clientes")
@Getter
@Setter
@NoArgsConstructor
public class Cliente {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 100)
  private String nombre;

  @Column(nullable = false, unique = true, length = 30)
  private String documento;

  @Column(nullable = false, length = 150)
  private String correo;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private TipoCliente tipo;

  public enum TipoCliente {
    REGULAR,
    CORPORATIVO
  }
}
