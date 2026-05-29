package by.aliyeva.ecommerce.dto;

import lombok.Data;

@Data
public class UserInfoResponse {

  private Long id;

  private String name;

  private String surname;

  private String birthDate;

  private String email;
}
