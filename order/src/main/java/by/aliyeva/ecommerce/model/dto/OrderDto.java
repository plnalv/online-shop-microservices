package by.aliyeva.ecommerce.model.dto;

import by.aliyeva.ecommerce.model.enums.OrderStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class OrderDto {

  private Long id;

  @NotBlank
  @Email
  private String userEmail;

  private OrderStatus status;

  private LocalDateTime creationDate;

  @NotEmpty
  @Valid
  private List<OrderItemDto> orderItems;
}
