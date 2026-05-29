package by.aliyeva.ecommerce.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Data;

@Data
public class CardInfoCreateUpdateDto {

  @NotNull(message = "User id cannot be null")
  private Long userId;

  @NotBlank(message = "Number cannot be blank")
  @Pattern(regexp = "\\d{12,16}", message = "Card number must be 12-16 digits")
  private String number;

  @NotBlank(message = "Holder cannot be blank")
  @Size(max = 100)
  private String holder;

  @NotNull(message = "Expiration date cannot be null")
  @Future(message = "Expiration date must be in the future")
  private LocalDate expirationDate;
}

