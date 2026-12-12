package pe.edu.upsjb.soporte.ejercicio03.entity;

import jakarta.persistence.*;
import lombok.*;
import pe.edu.upsjb.soporte.ejercicio01.TipoServicio;

@Entity
@Table(name = "tecnicos")
@Getter
@Setter
@NoArgsConstructor
public class Tecnico {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 100)
  private String nombre;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private Especialidad especialidad;

  @Column(nullable = false)
  private boolean activo;

  public enum Especialidad {
    SOFTWARE,
    HARDWARE,
    AMBAS;

    public boolean compatible(TipoServicio tipo) {
      return this == AMBAS || name().equals(tipo.name());
    }
  }
}
