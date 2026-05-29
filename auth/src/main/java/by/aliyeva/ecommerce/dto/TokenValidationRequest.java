package by.aliyeva.ecommerce.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TokenValidationRequest {

  @NotBlank
  private String accessToken;
}
