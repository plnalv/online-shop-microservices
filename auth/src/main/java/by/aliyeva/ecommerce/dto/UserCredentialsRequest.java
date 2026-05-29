package by.aliyeva.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserCredentialsRequest {

  @NotBlank
  @Size(max = 255)
  private String login;

  @NotBlank
  @Size(max = 255)
  private String password;
}
