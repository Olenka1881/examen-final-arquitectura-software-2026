package pe.edu.upsjb.soporte.ejercicio03.repository;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upsjb.soporte.ejercicio03.entity.HistorialEstado;

public interface HistorialRepository extends JpaRepository<HistorialEstado, UUID> {
  List<HistorialEstado> findBySolicitudIdOrderByFechaCambioAscVersionResultanteAsc(Long solicitud);

  long countBySolicitudId(Long id);
}
