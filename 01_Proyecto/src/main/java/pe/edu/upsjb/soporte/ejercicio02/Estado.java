package pe.edu.upsjb.soporte.ejercicio02;

public enum Estado {
  REGISTRADA,
  ASIGNADA,
  EN_ATENCION,
  EN_ESPERA,
  RESUELTA,
  CANCELADA;

  public boolean terminal() {
    return this == RESUELTA || this == CANCELADA;
  }
}
