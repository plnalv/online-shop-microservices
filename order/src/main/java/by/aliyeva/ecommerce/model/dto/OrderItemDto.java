package by.aliyeva.ecommerce.model.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class OrderItemDto {

  private Long id;

  @NotNull
  @Positive
  private Long itemId;

  @NotNull
  @Positive
  private Integer quantity;
}
