package by.aliyeva.ecommerce.exception;

public class ItemNotFoundException extends RuntimeException{

  public ItemNotFoundException(String message) {
    super(message);
  }
}
