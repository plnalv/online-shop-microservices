package by.aliyeva.ecommerce.model.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class OrderItem {

  private Long id;
  private Long orderId;
  private Long itemId;
  private Integer quantity;
}
