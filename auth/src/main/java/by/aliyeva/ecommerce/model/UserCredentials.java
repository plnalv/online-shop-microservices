package by.aliyeva.ecommerce.model;

import lombok.Data;

@Data
public class UserCredentials {

  private Long id;

  private String login;

  private String passwordHash;

  private Long userId;
}
