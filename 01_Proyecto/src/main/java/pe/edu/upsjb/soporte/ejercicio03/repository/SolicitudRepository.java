package pe.edu.upsjb.soporte.ejercicio03.repository;

import java.math.BigDecimal;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import pe.edu.upsjb.soporte.ejercicio01.Prioridad;
import pe.edu.upsjb.soporte.ejercicio02.Estado;
import pe.edu.upsjb.soporte.ejercicio03.entity.Solicitud;

public interface SolicitudRepository
    extends JpaRepository<Solicitud, Long>, JpaSpecificationExecutor<Solicitud> {
  boolean existsByClienteId(Long id);

  boolean existsByTecnicoId(Long id);

  long countByEstado(Estado estado);

  long countByPrioridadInAndEstadoNotIn(
      Collection<Prioridad> prioridades, Collection<Estado> estados);

  long countByTecnicoIdAndEstadoIn(Long tecnico, Collection<Estado> estados);

  @Query("select coalesce(sum(s.costoTotal),0) from Solicitud s where s.estado = :estado")
  BigDecimal ingresos(Estado estado);
}
