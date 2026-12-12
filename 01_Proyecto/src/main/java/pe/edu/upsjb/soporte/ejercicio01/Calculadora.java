package pe.edu.upsjb.soporte.ejercicio01;

import java.math.*;
import org.springframework.stereotype.Component;

@Component
public class Calculadora {
  public record Desglose(
      BigDecimal tarifaEquipos,
      BigDecimal descuentoVolumen,
      BigDecimal descuentoCorporativo,
      BigDecimal recargoUrgencia,
      BigDecimal total) {}

  public Desglose calcular(
      TipoServicio tipo, int equipos, Prioridad prioridad, boolean corporativo) {
    validar(tipo, equipos, prioridad);
    BigDecimal base = tipo.tarifa().multiply(BigDecimal.valueOf(equipos));
    BigDecimal tasa =
        equipos >= 6
            ? new BigDecimal("0.15")
            : equipos >= 3 ? new BigDecimal("0.10") : BigDecimal.ZERO;
    BigDecimal volumen = base.multiply(tasa);
    BigDecimal empresa =
        corporativo ? base.subtract(volumen).multiply(new BigDecimal("0.05")) : BigDecimal.ZERO;
    BigDecimal total =
        base.subtract(volumen)
            .subtract(empresa)
            .add(prioridad.recargo())
            .setScale(2, RoundingMode.HALF_UP);
    return new Desglose(base, volumen, empresa, prioridad.recargo(), total);
  }

  public void validar(TipoServicio tipo, int equipos, Prioridad prioridad) {
    if (tipo == null || prioridad == null || equipos < 1 || equipos > 10)
      throw new IllegalArgumentException(
          "Tipo y prioridad obligatorios; equipos debe estar entre 1 y 10");
  }

  public TipoServicio interpretarTipo(String valor) {
    try {
      return TipoServicio.valueOf(valor);
    } catch (Exception ex) {
      throw new IllegalArgumentException("Tipo inválido");
    }
  }
}
