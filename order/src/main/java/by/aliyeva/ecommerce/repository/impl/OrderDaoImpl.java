package by.aliyeva.ecommerce.repository.impl;

import by.aliyeva.ecommerce.mapper.OrderRowMapper;
import by.aliyeva.ecommerce.model.entity.Order;
import by.aliyeva.ecommerce.repository.OrderDao;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class OrderDaoImpl implements OrderDao {

  private final JdbcTemplate jdbcTemplate;
  private final OrderItemDaoImpl orderItemDao;
  private final OrderRowMapper orderRowMapper;

  private static final class SQL {
    static final String SAVE_ORDER = "INSERT INTO orders (user_id, status, creation_date) VALUES(?, ?, ?) ";
    static final String GET_ORDER_BY_ID = "SELECT * FROM orders WHERE id = ?";
    static final String GET_ORDERS_BY_IDS = "SELECT * FROM orders WHERE id IN (%s)";
    static final String GET_ORDERS_BY_STATUSES = "SELECT * FROM orders WHERE status IN (%s)";
    static final String UPDATE_ORDER_BY_ID = "UPDATE orders SET user_id = ?, status = ? WHERE id = ?";
    static final String DELETE_ORDER_BY_ID = "DELETE FROM orders WHERE id = ?";
  }

  @Override
  public Order createOrder(Order order) {
    KeyHolder keyHolder = new GeneratedKeyHolder();

    jdbcTemplate.update(connection -> {
      PreparedStatement ps = connection.prepareStatement(SQL.SAVE_ORDER, new String[]{"id"});
      ps.setLong(1, order.getUserId());
      ps.setString(2, order.getStatus().name());
      ps.setTimestamp(3, Timestamp.valueOf(order.getCreationDate()));
      return ps;
    }, keyHolder);

    order.setId(keyHolder.getKey().longValue());

    if(order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
      order.getOrderItems().forEach(item -> {
        item.setOrderId(order.getId());
      });
      orderItemDao.saveOrderItems(order.getOrderItems());

      order.setOrderItems(orderItemDao.getOrderItemsByOrderId(order.getId()));
    }

    return order;
  }

  @Override
  public Optional<Order> getOrderById(Long id) {
    try {
      Order order = jdbcTemplate.queryForObject(SQL.GET_ORDER_BY_ID, orderRowMapper, id);
      if (order != null) {
        order.setOrderItems(orderItemDao.getOrderItemsByOrderId(order.getId()));
      }
      return Optional.ofNullable(order);
    } catch (EmptyResultDataAccessException e) {
      return Optional.empty();
    }
  }

  @Override
  public List<Order> getOrdersByIds(List<Long> ids) {
    if (ids.isEmpty()) {
      return List.of();
    }

    String placeholders = String.join(", ", Collections.nCopies(ids.size(), "?"));
    String sql = String.format(SQL.GET_ORDERS_BY_IDS, placeholders);

    List<Order> orders = jdbcTemplate.query(sql, orderRowMapper, ids.toArray());

    orders.forEach(order -> {
      order.setOrderItems((orderItemDao.getOrderItemsByOrderId(order.getId())));
    });

    return orders;
  }

  @Override
  public List<Order> getOrdersByStatuses(List<String> statuses) {
    if (statuses.isEmpty()) {
      return List.of();
    }

    String placeholders = String.join(", ", Collections.nCopies(statuses.size(), "?"));
    String sql = String.format(SQL.GET_ORDERS_BY_STATUSES, placeholders);

    List<Order> orders = jdbcTemplate.query(sql, orderRowMapper, statuses.toArray());

    orders.forEach(order -> {
      order.setOrderItems((orderItemDao.getOrderItemsByOrderId(order.getId())));
    });

    return orders;
  }

  @Override
  public Order updateOrder(Order order) {
    jdbcTemplate.update(SQL.UPDATE_ORDER_BY_ID,
        order.getUserId(),
        order.getStatus().name(),
        order.getId());

    return order;
  }

  @Override
  public void deleteOrder(Long id) {
    orderItemDao.deleteOrderItemsByOrderId(id);
    jdbcTemplate.update(SQL.DELETE_ORDER_BY_ID, id);
  }
}
