package pe.edu.upsjb.soporte.ejercicio03.repository;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.*;
import pe.edu.upsjb.soporte.ejercicio03.entity.Solicitud;
import pe.edu.upsjb.soporte.ejercicio02.Estado;
import pe.edu.upsjb.soporte.ejercicio01.Prioridad;
public interface SolicitudRepository extends JpaRepository<Solicitud,Long>,JpaSpecificationExecutor<Solicitud> {
 boolean existsByClienteId(Long id);
 boolean existsByTecnicoId(Long id);
 long countByEstado(Estado estado);
 long countByPrioridadInAndEstadoNotIn(Collection<Prioridad> prioridades,Collection<Estado> estados);
 long countByTecnicoIdAndEstadoIn(Long tecnico,Collection<Estado> estados);
 @Query("select coalesce(sum(s.costoTotal),0) from Solicitud s where s.estado = :estado")
 BigDecimal ingresos(Estado estado);
}
