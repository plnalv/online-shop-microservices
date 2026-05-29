package by.aliyeva.ecommerce.repository.impl;

import by.aliyeva.ecommerce.mapper.OrderItemRowMapper;
import by.aliyeva.ecommerce.model.entity.OrderItem;
import by.aliyeva.ecommerce.repository.OrderItemDao;
import java.sql.PreparedStatement;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class OrderItemDaoImpl implements OrderItemDao {

  private final JdbcTemplate jdbcTemplate;
  private final OrderItemRowMapper orderItemRowMapper;

  private static final class SQL {
    static final String SAVE_ORDER_ITEM = "INSERT INTO order_items (order_id, item_id, quantity) VALUES (?, ?, ?)";
    static final String GET_ORDER_ITEMS_BY_ORDER_ID = "SELECT * FROM order_items WHERE order_id = ?";
    static final String DELETE_ORDER_ITEMS_BY_ORDER_ID = "DELETE FROM order_items WHERE order_id = ?";
  }

  @Override
  public void saveOrderItems(List<OrderItem> orderItems) {

    jdbcTemplate.batchUpdate(SQL.SAVE_ORDER_ITEM, orderItems, orderItems.size(),
        (PreparedStatement ps, OrderItem orderItem) -> {
          ps.setLong(1, orderItem.getOrderId());
          ps.setLong(2, orderItem.getItemId());
          ps.setInt(3, orderItem.getQuantity());
        });
  }

  @Override
  public List<OrderItem> getOrderItemsByOrderId(Long orderId) {
    return jdbcTemplate.query(SQL.GET_ORDER_ITEMS_BY_ORDER_ID, orderItemRowMapper, orderId);
  }

  @Override
  public void deleteOrderItemsByOrderId(Long orderId) {
    jdbcTemplate.update(SQL.DELETE_ORDER_ITEMS_BY_ORDER_ID, orderId);
  }
}
