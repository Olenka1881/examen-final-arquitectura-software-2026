package pe.edu.upsjb.soporte.ejercicio01;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CalculadoraTest {
  private final Calculadora calculadora = new Calculadora();

  // Oráculo independiente: 60*c*(1-d), sin invocar la implementación para calcular esperados.
  @ParameterizedTest
  @CsvSource({"1,60.00", "3,162.00", "5,270.00", "6,306.00", "10,510.00"})
  void limites(int cantidad, String esperado) {
    assertEquals(
        new BigDecimal(esperado),
        calculadora.calcular(TipoServicio.SOFTWARE, cantidad, Prioridad.NORMAL, false).total());
  }

  @Test
  void cero() {
    assertThrows(
        IllegalArgumentException.class,
        () -> calculadora.calcular(TipoServicio.SOFTWARE, 0, Prioridad.NORMAL, false));
  }

  @Test
  void once() {
    assertThrows(
        IllegalArgumentException.class,
        () -> calculadora.calcular(TipoServicio.SOFTWARE, 11, Prioridad.NORMAL, false));
  }

  @Test
  void tipoInvalido() {
    assertThrows(IllegalArgumentException.class, () -> calculadora.interpretarTipo("IMPRESORA"));
  }

  @Test
  void tipoNulo() {
    assertThrows(
        IllegalArgumentException.class,
        () -> calculadora.calcular(null, 1, Prioridad.NORMAL, false));
  }

  @Test
  void prioridadNula() {
    assertThrows(
        IllegalArgumentException.class,
        () -> calculadora.calcular(TipoServicio.SOFTWARE, 1, null, false));
  }

  @Test
  void corporativaCritica() {
    // 100*10=1000; 150 de volumen; 42.50 corporativo; 70 urgencia => 877.50.
    var d = calculadora.calcular(TipoServicio.HARDWARE, 10, Prioridad.CRITICA, true);
    assertEquals(new BigDecimal("1000"), d.tarifaEquipos());
    assertEquals(0, new BigDecimal("150").compareTo(d.descuentoVolumen()));
    assertEquals(0, new BigDecimal("42.50").compareTo(d.descuentoCorporativo()));
    assertEquals(new BigDecimal("70"), d.recargoUrgencia());
    assertEquals(new BigDecimal("877.50"), d.total());
  }

  @Test
  void urgenciaNoSeDescuenta() {
    assertEquals(
        new BigDecimal("183.90"),
        calculadora.calcular(TipoServicio.SOFTWARE, 3, Prioridad.URGENTE, true).total());
  }

  @Test
  void dosEquiposSinVolumen() {
    assertEquals(
        new BigDecimal("200.00"),
        calculadora.calcular(TipoServicio.HARDWARE, 2, Prioridad.NORMAL, false).total());
  }

  @Test
  void escalaFinal() {
    assertEquals(
        2, calculadora.calcular(TipoServicio.SOFTWARE, 6, Prioridad.CRITICA, true).total().scale());
  }
}
