package by.aliyeva.ecommerce.service;

import by.aliyeva.ecommerce.client.UserClient;
import by.aliyeva.ecommerce.client.UserDto;
import by.aliyeva.ecommerce.exception.ItemNotFoundException;
import by.aliyeva.ecommerce.exception.OrderNotFoundException;
import by.aliyeva.ecommerce.kafka.event.OrderCreatedEvent;
import by.aliyeva.ecommerce.kafka.producer.OrderProducer;
import by.aliyeva.ecommerce.mapper.OrderMapper;
import by.aliyeva.ecommerce.model.dto.OrderDto;
import by.aliyeva.ecommerce.model.dto.OrderItemDto;
import by.aliyeva.ecommerce.model.dto.OrderResponseDto;
import by.aliyeva.ecommerce.model.entity.Item;
import by.aliyeva.ecommerce.model.entity.Order;
import by.aliyeva.ecommerce.model.enums.OrderStatus;
import by.aliyeva.ecommerce.repository.ItemDao;
import by.aliyeva.ecommerce.repository.OrderDao;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderService {

  private final OrderDao orderDao;
  private final OrderMapper orderMapper;
  private final UserClient userClient;
  private final ItemDao itemDao;
  private final OrderProducer orderProducer;

  public OrderResponseDto createOrder(OrderDto orderDto) {
    UserDto user = userClient.getUserByEmail(orderDto.getUserEmail());

    Order order = orderMapper.toEntity(orderDto);
    order.setUserId(user.getId());
    order.setStatus(OrderStatus.PENDING);
    order.setCreationDate(LocalDateTime.now());

    orderDao.createOrder(order);

    BigDecimal totalAmount = BigDecimal.ZERO;
    for (OrderItemDto orderItemDto : orderDto.getOrderItems()) {
      Item item = itemDao.getItemById(orderItemDto.getItemId())
          .orElseThrow(() -> new ItemNotFoundException("Item not found: " + orderItemDto.getItemId()));
      BigDecimal itemTotal = item.getPrice().multiply(BigDecimal.valueOf(orderItemDto.getQuantity()));
      totalAmount = totalAmount.add(itemTotal);
    }

    OrderCreatedEvent event = new OrderCreatedEvent(
        order.getId(),
        order.getUserId(),
        totalAmount
    );

    orderProducer.sendOrderCreatedEvent(event);

    OrderDto responseOrderDto = orderMapper.toDto(order);
    responseOrderDto.setUserEmail(user.getEmail());

    return new OrderResponseDto(responseOrderDto, user);
  }

  public OrderResponseDto getOrderById(Long id) {
    Order order = orderDao.getOrderById(id)
        .orElseThrow(() -> new OrderNotFoundException("Order with id " + id + " not found"));

    UserDto user = userClient.getUserById(order.getUserId());

    OrderDto responseOrderDto = orderMapper.toDto(order);
    responseOrderDto.setUserEmail(user.getEmail());

    return new OrderResponseDto(responseOrderDto, user);
  }

  public List<OrderResponseDto> getOrdersByIds(List<Long> ids) {
    return orderDao.getOrdersByIds(ids).stream()
        .map(order -> {
          UserDto user = userClient.getUserById(order.getUserId());
          OrderDto responseOrderDto = orderMapper.toDto(order);
          responseOrderDto.setUserEmail(user.getEmail());

          return new OrderResponseDto(responseOrderDto, user);
        })
        .toList();
  }

  public List<OrderResponseDto> getOrdersByStatuses(List<String> statuses) {
    return orderDao.getOrdersByStatuses(statuses).stream()
        .map(order -> {
          UserDto user = userClient.getUserById(order.getUserId());
          OrderDto responseOrderDto = orderMapper.toDto(order);
          responseOrderDto.setUserEmail(user.getEmail());

          return new OrderResponseDto(responseOrderDto, user);
        })
        .toList();
  }

  @Transactional
  public OrderResponseDto updateOrder(Long id, OrderStatus newStatus) {
    Order order = orderDao.getOrderById(id)
        .orElseThrow(() -> new OrderNotFoundException("Order with id " + id + " not found"));

    order.setStatus(newStatus);
    orderDao.updateOrder(order);

    UserDto user = userClient.getUserById(order.getUserId());

    OrderDto responseOrderDto = orderMapper.toDto(order);
    responseOrderDto.setUserEmail(user.getEmail());

    return new OrderResponseDto(responseOrderDto, user);
  }

  @Transactional
  public void updateOrderStatus(Long id, OrderStatus newStatus) {
    Order order = orderDao.getOrderById(id)
        .orElseThrow(() -> new OrderNotFoundException("Order with id " + id + " not found"));

    order.setStatus(newStatus);
    orderDao.updateOrder(order);
  }

  @Transactional
  public void deleteOrder(Long id) {
    orderDao.getOrderById(id)
        .orElseThrow(() -> new OrderNotFoundException("Order with id " + id + " not found"));

    orderDao.deleteOrder(id);
  }
}
