package by.aliyeva.ecommerce.repository;

import by.aliyeva.ecommerce.model.entity.Order;
import java.util.List;
import java.util.Optional;

public interface OrderDao {

  Order createOrder(Order order);

  Optional<Order> getOrderById(Long id);

  List<Order> getOrdersByIds(List<Long> ids);

  List<Order> getOrdersByStatuses(List<String> statuses);

  Order updateOrder(Order order);

  void deleteOrder(Long id);
}
