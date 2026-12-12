package pe.edu.upsjb.soporte.ejercicio02;

import org.springframework.stereotype.Component;

@Component
public class LegacyAdapter implements Notificador {
  private final NotificadorLegacy legacy = new NotificadorLegacy();

  @Override
  public void notificar(String destino, String mensaje) {
    legacy.enviar(destino, mensaje);
  }
}
