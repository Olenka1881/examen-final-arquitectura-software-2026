package pe.edu.upsjb.soporte.ejercicio03.repository;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upsjb.soporte.ejercicio03.entity.Tecnico;

public interface TecnicoRepository extends JpaRepository<Tecnico, Long> {
  List<Tecnico> findByActivoTrueOrderByNombreAsc();

  List<Tecnico> findAllByOrderByNombreAsc();
}
