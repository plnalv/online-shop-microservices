package by.aliyeva.ecommerce.exception.handler;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;

import by.aliyeva.ecommerce.exception.DuplicateUserException;
import by.aliyeva.ecommerce.exception.InvalidCredsException;
import by.aliyeva.ecommerce.exception.InvalidTokenException;
import by.aliyeva.ecommerce.exception.RegistrationException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(DuplicateUserException.class)
  public ResponseEntity<ErrorResponse> handle(DuplicateUserException exp, HttpServletRequest request) {
    return ResponseEntity
        .status(CONFLICT)
        .body(new ErrorResponse(
            CONFLICT.value(),
            exp.getMessage(),
            request.getRequestURI(),
            LocalDateTime.now())
        );
  }

  @ExceptionHandler(InvalidCredsException.class)
  public ResponseEntity<ErrorResponse> handle(InvalidCredsException exp, HttpServletRequest request) {
    return ResponseEntity
        .status(UNAUTHORIZED)
        .body(new ErrorResponse(
            UNAUTHORIZED.value(),
            exp.getMessage(),
            request.getRequestURI(),
            LocalDateTime.now())
        );
  }

  @ExceptionHandler(InvalidTokenException.class)
  public ResponseEntity<ErrorResponse> handle(InvalidTokenException exp, HttpServletRequest request) {
    return ResponseEntity
        .status(UNAUTHORIZED)
        .body(new ErrorResponse(
            UNAUTHORIZED.value(),
            exp.getMessage(),
            request.getRequestURI(),
            LocalDateTime.now())
        );
  }

  @ExceptionHandler(RegistrationException.class)
  public ResponseEntity<ErrorResponse> handle(RegistrationException exp, HttpServletRequest request) {
    return ResponseEntity
        .status(INTERNAL_SERVER_ERROR)
        .body(new ErrorResponse(
            INTERNAL_SERVER_ERROR.value(),
            exp.getMessage(),
            request.getRequestURI(),
            LocalDateTime.now())
        );
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handle(Exception exp, HttpServletRequest request) {
    return ResponseEntity
        .status(INTERNAL_SERVER_ERROR)
        .body(new ErrorResponse(
            INTERNAL_SERVER_ERROR.value(),
            exp.getMessage(),
            request.getRequestURI(),
            LocalDateTime.now())
        );
  }
}
