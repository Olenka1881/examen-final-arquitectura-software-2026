package pe.edu.upsjb.soporte.ejercicio03.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import pe.edu.upsjb.soporte.shared.BusinessException;

@ControllerAdvice(assignableTypes = WebController.class)
public class WebErrorHandler {
  @ExceptionHandler(Exception.class)
  public ModelAndView error(Exception e) {
    HttpStatus status =
        e instanceof BusinessException b
            ? b.status
            : e instanceof org.springframework.dao.DataIntegrityViolationException
                    || e instanceof org.springframework.orm.ObjectOptimisticLockingFailureException
                ? HttpStatus.CONFLICT
                : HttpStatus.BAD_REQUEST;
    ModelAndView m = new ModelAndView("error");
    m.setStatus(status);
    m.addObject("codigo", status.value());
    m.addObject(
        "mensaje",
        e instanceof BusinessException
            ? e.getMessage()
            : "Revise los datos. La operación fue rechazada sin guardar cambios.");
    return m;
  }
}
