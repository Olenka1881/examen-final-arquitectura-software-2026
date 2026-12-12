package pe.edu.upsjb.soporte.ejercicio04;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IdempotenciaRepository extends JpaRepository<Idempotencia, String> {}
