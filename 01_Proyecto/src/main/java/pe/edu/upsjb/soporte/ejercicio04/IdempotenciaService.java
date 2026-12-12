package pe.edu.upsjb.soporte.ejercicio04;

import static pe.edu.upsjb.soporte.shared.Dtos.*;

import jakarta.persistence.EntityManager;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upsjb.soporte.ejercicio03.service.SolicitudService;
import pe.edu.upsjb.soporte.shared.*;

@Service
@RequiredArgsConstructor
public class IdempotenciaService {
  private final IdempotenciaRepository claves;
  private final SolicitudService solicitudes;
  private final EntityManager em;

  public record Resultado(SolicitudView solicitud, boolean creada) {}

  @Transactional
  public Resultado crear(String clave, CrearSolicitud d) {
    if (clave == null || clave.isBlank() || clave.length() > 120)
      throw BusinessException.invalid("Idempotency-Key obligatorio, máximo 120 caracteres");
    String huella = hash(d.clienteId() + "|" + d.tipo() + "|" + d.equipos() + "|" + d.prioridad());
    // Bloqueo por clave, válido entre todas las instancias. Colisiones de hash solo serializan
    // claves ajenas.
    // READ COMMITTED permite observar el commit del primer POST al liberarse el bloqueo.
    em.createNativeQuery("select pg_advisory_xact_lock(hashtextextended(cast(:clave as text), 0))")
        .setParameter("clave", clave)
        .getSingleResult();
    var anterior = claves.findById(clave);
    if (anterior.isPresent()) {
      if (!anterior.get().getHuella().equals(huella))
        throw BusinessException.conflict("Clave reutilizada con contenido diferente");
      return new Resultado(solicitudes.detalle(anterior.get().getSolicitud().getId()), false);
    }
    SolicitudView creada = solicitudes.crear(d);
    Idempotencia i = new Idempotencia();
    i.setClave(clave);
    i.setHuella(huella);
    i.setSolicitud(solicitudes.obtener(creada.id()));
    claves.saveAndFlush(i);
    return new Resultado(creada, true);
  }

  private String hash(String input) {
    try {
      return HexFormat.of()
          .formatHex(
              MessageDigest.getInstance("SHA-256").digest(input.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception ex) {
      throw new IllegalStateException(ex);
    }
  }
}
