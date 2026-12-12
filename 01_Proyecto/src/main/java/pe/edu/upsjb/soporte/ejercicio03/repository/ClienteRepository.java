package pe.edu.upsjb.soporte.ejercicio03.repository;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upsjb.soporte.ejercicio03.entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
  boolean existsByDocumento(String documento);

  Optional<Cliente> findByDocumento(String documento);

  List<Cliente> findAllByOrderByNombreAsc();
}
