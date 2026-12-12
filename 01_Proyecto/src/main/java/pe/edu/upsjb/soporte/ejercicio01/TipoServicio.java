package pe.edu.upsjb.soporte.ejercicio01;

import java.math.BigDecimal;

public enum TipoServicio {
  SOFTWARE("60"),
  HARDWARE("100");
  private final BigDecimal tarifa;

  TipoServicio(String tarifa) {
    this.tarifa = new BigDecimal(tarifa);
  }

  public BigDecimal tarifa() {
    return tarifa;
  }
}
