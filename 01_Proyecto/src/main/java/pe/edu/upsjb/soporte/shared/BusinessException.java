package pe.edu.upsjb.soporte.shared;

import org.springframework.http.HttpStatus;

public class BusinessException extends RuntimeException {
  public final String code;
  public final HttpStatus status;

  public BusinessException(String code, String message, HttpStatus status) {
    super(message);
    this.code = code;
    this.status = status;
  }

  public static BusinessException conflict(String msg) {
    return new BusinessException("CONFLICTO", msg, HttpStatus.CONFLICT);
  }

  public static BusinessException missing(String msg) {
    return new BusinessException("NO_ENCONTRADO", msg, HttpStatus.NOT_FOUND);
  }

  public static BusinessException invalid(String msg) {
    return new BusinessException("ENTRADA_INVALIDA", msg, HttpStatus.BAD_REQUEST);
  }
}
