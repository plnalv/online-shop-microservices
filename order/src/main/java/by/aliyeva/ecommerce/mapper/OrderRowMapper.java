package by.aliyeva.ecommerce.mapper;

import by.aliyeva.ecommerce.model.entity.Order;
import by.aliyeva.ecommerce.model.enums.OrderStatus;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

@Component
public class OrderRowMapper implements RowMapper<Order> {

  @Override
  public Order mapRow(ResultSet rs, int rowNum) throws SQLException {
    Order order = new Order();
    order.setId(rs.getLong("id"));
    order.setUserId(rs.getLong("user_id"));
    order.setStatus(OrderStatus.valueOf(rs.getString("status")));
    order.setCreationDate(rs.getTimestamp("creation_date").toLocalDateTime());
    return order;
  }
}
