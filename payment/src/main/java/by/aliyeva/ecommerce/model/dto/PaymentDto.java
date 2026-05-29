package by.aliyeva.ecommerce.model.dto;

import by.aliyeva.ecommerce.model.enums.PaymentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class PaymentDto {

  private String id;

  @NotBlank
  private String orderId;

  @NotBlank
  private String userId;

  private PaymentStatus status;

  private LocalDateTime timestamp;

  @NotNull
  @Positive
  private BigDecimal amount;
}