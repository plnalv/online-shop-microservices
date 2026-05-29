package by.aliyeva.ecommerce.exception;

public class InvalidTokenException extends RuntimeException{

  public InvalidTokenException(String message) {
    super(message);
  }
}
