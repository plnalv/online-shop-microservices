package by.aliyeva.ecommerce.repository;

import by.aliyeva.ecommerce.model.entity.OrderItem;
import java.util.List;

public interface OrderItemDao {

  void saveOrderItems(List<OrderItem> orderItems);

  List<OrderItem> getOrderItemsByOrderId(Long orderId);

  void deleteOrderItemsByOrderId(Long orderId);
}
