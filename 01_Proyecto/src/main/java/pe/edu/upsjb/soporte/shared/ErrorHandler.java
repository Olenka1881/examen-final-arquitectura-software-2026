package pe.edu.upsjb.soporte.shared;

import java.time.Instant;
import org.springframework.dao.*;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = pe.edu.upsjb.soporte.ejercicio04.ApiController.class)
public class ErrorHandler {
  public record Error(String codigo, String mensaje, Instant fecha) {}

  @ExceptionHandler(BusinessException.class)
  ResponseEntity<Error> business(BusinessException e) {
    return ResponseEntity.status(e.status).body(new Error(e.code, e.getMessage(), Instant.now()));
  }

  @ExceptionHandler({
    MethodArgumentNotValidException.class,
    BindException.class,
    MethodArgumentTypeMismatchException.class,
    HttpMessageNotReadableException.class,
    IllegalArgumentException.class,
    MissingServletRequestParameterException.class
  })
  ResponseEntity<Error> invalid(Exception e) {
    return ResponseEntity.badRequest()
        .body(
            new Error(
                "ENTRADA_INVALIDA",
                "Revise los campos, tipos y límites de la petición",
                Instant.now()));
  }

  @ExceptionHandler({
    DataIntegrityViolationException.class,
    ObjectOptimisticLockingFailureException.class
  })
  ResponseEntity<Error> conflict(Exception e) {
    return ResponseEntity.status(409)
        .body(
            new Error(
                "CONFLICTO", "Duplicidad, recurso vinculado o versión obsoleta", Instant.now()));
  }

  @ExceptionHandler(Exception.class)
  ResponseEntity<Error> unknown(Exception e) {
    org.slf4j.LoggerFactory.getLogger(getClass()).error("Error de API", e);
    return ResponseEntity.internalServerError()
        .body(new Error("ERROR_INTERNO", "La operación no pudo completarse", Instant.now()));
  }
}
