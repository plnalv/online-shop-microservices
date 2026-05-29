package by.aliyeva.ecommerce.model.entity;

import by.aliyeva.ecommerce.model.enums.OrderStatus;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Order {

  private Long id;
  private Long userId;
  private OrderStatus status;
  private LocalDateTime creationDate;
  private List<OrderItem> orderItems;
}
