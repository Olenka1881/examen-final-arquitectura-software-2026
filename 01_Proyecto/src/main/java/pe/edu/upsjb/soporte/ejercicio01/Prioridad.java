package pe.edu.upsjb.soporte.ejercicio01;

import java.math.BigDecimal;

public enum Prioridad {
  NORMAL("0"),
  URGENTE("30"),
  CRITICA("70");
  private final BigDecimal recargo;

  Prioridad(String importe) {
    recargo = new BigDecimal(importe);
  }

  public BigDecimal recargo() {
    return recargo;
  }
}
