package by.aliyeva.ecommerce.handler;

import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import by.aliyeva.ecommerce.exception.DuplicateResourceException;
import by.aliyeva.ecommerce.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponse> handle(ResourceNotFoundException exp, HttpServletRequest request) {
    return ResponseEntity
        .status(NOT_FOUND)
        .body(new ErrorResponse(
            NOT_FOUND.value(),
            exp.getMessage(),
            request.getRequestURI(),
            LocalDateTime.now())
        );
  }

  @ExceptionHandler(DuplicateResourceException.class)
  public ResponseEntity<ErrorResponse> handle(DuplicateResourceException exp, HttpServletRequest request) {
    return ResponseEntity
        .status(CONFLICT)
        .body(new ErrorResponse(
            CONFLICT.value(),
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

