package by.aliyeva.ecommerce.exception.handler;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import by.aliyeva.ecommerce.exception.ItemNotFoundException;
import by.aliyeva.ecommerce.exception.OrderNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(OrderNotFoundException.class)
  public ResponseEntity<ErrorResponse> handler(OrderNotFoundException exp, HttpServletRequest request) {
    return ResponseEntity
        .status(NOT_FOUND)
        .body(new ErrorResponse(
            NOT_FOUND.value(),
            exp.getMessage(),
            request.getRequestURI(),
            LocalDateTime.now()
        ));
  }

  @ExceptionHandler(ItemNotFoundException.class)
  public ResponseEntity<ErrorResponse> handler(ItemNotFoundException exp, HttpServletRequest request) {
    return ResponseEntity
        .status(NOT_FOUND)
        .body(new ErrorResponse(
            NOT_FOUND.value(),
            exp.getMessage(),
            request.getRequestURI(),
            LocalDateTime.now()
        ));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handler(Exception exp, HttpServletRequest request) {
    return ResponseEntity
        .status(INTERNAL_SERVER_ERROR)
        .body(new ErrorResponse(
            INTERNAL_SERVER_ERROR.value(),
            exp.getMessage(),
            request.getRequestURI(),
            LocalDateTime.now()
        ));
  }
}
