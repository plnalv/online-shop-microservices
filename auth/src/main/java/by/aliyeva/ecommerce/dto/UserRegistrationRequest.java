package by.aliyeva.ecommerce.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserRegistrationRequest {

  @NotNull
  @Valid
  private UserCredentialsRequest credentials;

  @NotNull
  @Valid
  private UserInfoRequest userInfo;
}
