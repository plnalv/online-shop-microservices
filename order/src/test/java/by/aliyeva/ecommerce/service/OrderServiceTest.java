package by.aliyeva.ecommerce.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.core.type.TypeReference;
import by.aliyeva.ecommerce.client.UserClient;
import by.aliyeva.ecommerce.client.UserDto;
import by.aliyeva.ecommerce.exception.OrderNotFoundException;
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
import by.aliyeva.ecommerce.util.TestDataLoader;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

  @Mock
  private OrderDao orderDao;

  @Mock
  private ItemDao itemDao;

  @Mock
  private OrderMapper orderMapper;

  @Mock
  private UserClient userClient;

  @Mock
  private OrderProducer orderProducer;

  @InjectMocks
  private OrderService orderService;

  private Map<String, UserDto> users;
  private Map<String, OrderDto> orderDtos;
  private Map<String, Order> orderEntities;

  @BeforeEach
  void init() {

    users = TestDataLoader.loadTestData("users.json", new TypeReference<Map<String, UserDto>>() {});

    orderDtos = TestDataLoader.loadTestData("order-dtos.json", new TypeReference<Map<String, OrderDto>>() {});

    orderEntities = TestDataLoader.loadTestData("order-entities.json", new TypeReference<Map<String, Order>>() {});
  }

  private UserDto findUserByEmail(String email) {

    return users.values().stream()
        .filter(user -> user.getEmail().equals(email))
        .findFirst()
        .orElseThrow(() -> new RuntimeException("User with email " + email + " not found"));
  }

  private UserDto findUserById(Long id) {

    return users.values().stream()
        .filter(user -> user.getId().equals(id))
        .findFirst()
        .orElseThrow(() -> new RuntimeException("User with id " + id + " not found"));
  }

  @Nested
  class CreateOrderTests {

    @Test
    void createOrder_WhenValidOrderDto_ThenShouldCreateOrder() {

      OrderDto orderDto = orderDtos.get("orderPending");
      UserDto user = findUserByEmail(orderDto.getUserEmail());
      Order orderEntity = orderEntities.get("orderEntity10");

      List<OrderItemDto> orderItems = orderDto.getOrderItems();

      Item mockItem1 = new Item();
      mockItem1.setId(orderItems.get(0).getItemId());
      mockItem1.setPrice(new BigDecimal("50.00"));

      Item mockItem2 = new Item();
      mockItem2.setId(orderItems.get(1).getItemId());
      mockItem2.setPrice(new BigDecimal("30.00"));

      when(userClient.getUserByEmail(orderDto.getUserEmail())).thenReturn(user);
      when(orderMapper.toEntity(orderDto)).thenReturn(orderEntity);
      when(orderDao.createOrder(any(Order.class))).thenReturn(orderEntity);
      when(itemDao.getItemById(orderItems.get(0).getItemId())).thenReturn(Optional.of(mockItem1));
      when(itemDao.getItemById(orderItems.get(1).getItemId())).thenReturn(Optional.of(mockItem2));
      when(orderMapper.toDto(orderEntity)).thenReturn(orderDto);

      OrderResponseDto result = orderService.createOrder(orderDto);

      assertAll(
          () -> assertNotNull(result),
          () -> assertEquals(orderDto, result.getOrder()),
          () -> assertEquals(user, result.getUser())
      );

      verify(userClient).getUserByEmail(orderDto.getUserEmail());
      verify(orderMapper).toEntity(orderDto);
      verify(orderDao).createOrder(orderEntity);
      verify(itemDao).getItemById(orderItems.get(0).getItemId());
      verify(itemDao).getItemById(orderItems.get(1).getItemId());
      verify(orderMapper).toDto(orderEntity);
      verify(orderProducer).sendOrderCreatedEvent(any());
    }
  }

  @Nested
  class GetOrderByIdTests {

    @Test
    void getOrderById_WhenOrderExists_ThenReturnOrder() {

      Long orderId = 10L;
      Order orderEntity = orderEntities.get("orderEntity10");
      UserDto user = findUserById(orderEntity.getUserId());
      OrderDto expectedOrderDto = orderDtos.get("orderPending");

      when(orderDao.getOrderById(orderId)).thenReturn(Optional.of(orderEntity));
      when(userClient.getUserById(orderEntity.getUserId())).thenReturn(user);
      when(orderMapper.toDto(orderEntity)).thenReturn(expectedOrderDto);

      OrderResponseDto result = orderService.getOrderById(orderId);

      assertAll(
          () -> assertNotNull(result),
          () -> assertEquals(expectedOrderDto, result.getOrder()),
          () -> assertEquals(user, result.getUser())
      );

      verify(orderDao).getOrderById(orderId);
      verify(userClient).getUserById(orderEntity.getUserId());
      verify(orderMapper).toDto(orderEntity);
    }

    @Test
    void getOrderById_WhenOrderNotExist_ThenThrowException() {

      Long orderId = 999L;

      when(orderDao.getOrderById(orderId)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> orderService.getOrderById(orderId))
          .isInstanceOf(OrderNotFoundException.class);

      verify(orderDao).getOrderById(999L);
      verify(userClient, never()).getUserById(any());
    }
  }

  @Nested
  class GetOrdersByIdsTests {

    @Test
    void getOrdersByIds_WhenOrdersExist_ThenShouldReturnOrders() {

      List<Long> orderIds = Arrays.asList(10L, 11L, 12L);
      List<Order> orderEntitiesList = Arrays.asList(
          orderEntities.get("orderEntity10"),
          orderEntities.get("orderEntity11"),
          orderEntities.get("orderEntity12")
      );
      List<OrderDto> expectedOrderDtos = Arrays.asList(
          orderDtos.get("orderPending"),
          orderDtos.get("orderProcessing"),
          orderDtos.get("orderCompleted")
      );

      when(orderDao.getOrdersByIds(orderIds)).thenReturn(orderEntitiesList);

      for (int i = 0; i < orderEntitiesList.size(); i++) {
        UserDto user = findUserById(orderEntitiesList.get(i).getUserId());
        when(userClient.getUserById(orderEntitiesList.get(i).getUserId())).thenReturn(user);
        when(orderMapper.toDto(orderEntitiesList.get(i))).thenReturn(expectedOrderDtos.get(i));
      }

      List<OrderResponseDto> results = orderService.getOrdersByIds(orderIds);

      assertAll(
          () -> assertNotNull(results),
          () -> assertEquals(orderIds.size(), results.size())
      );

      for (int i = 0; i < results.size(); i++) {
        assertEquals(expectedOrderDtos.get(i), results.get(i).getOrder());
        assertNotNull(results.get(i).getUser());
      }

      verify(orderDao).getOrdersByIds(orderIds);
      verify(userClient, times(orderIds.size())).getUserById(any());
      verify(orderMapper, times(orderIds.size())).toDto(any(Order.class));
    }

    @Test
    void getOrdersByIds_WhenEmptyList_ThenShouldReturnEmptyList() {

      List<Long> emptyOrderIds = List.of();

      when(orderDao.getOrdersByIds(emptyOrderIds)).thenReturn(List.of());

      List<OrderResponseDto> results = orderService.getOrdersByIds(emptyOrderIds);

      assertAll(
          () -> assertNotNull(results),
          () -> assertTrue(results.isEmpty())
      );

      verify(orderDao).getOrdersByIds(emptyOrderIds);
      verify(userClient, never()).getUserById(any());
    }
  }

  @Nested
  class GetOrdersByStatusesTests {

    @Test
    void getOrdersByStatuses_WhenOrdersWithStatusesExist_ThenShouldReturnOrders() {

      List<String> statuses = Arrays.asList("PENDING", "PROCESSING");
      List<Order> orderEntitiesList = Arrays.asList(
          orderEntities.get("orderEntity10"),
          orderEntities.get("orderEntity11")
      );
      List<OrderDto> expectedOrderDtos = Arrays.asList(
          orderDtos.get("orderPending"),
          orderDtos.get("orderProcessing")
      );

      when(orderDao.getOrdersByStatuses(statuses)).thenReturn(orderEntitiesList);

      for (int i = 0; i < orderEntitiesList.size(); i++) {
        UserDto user = findUserById(orderEntitiesList.get(i).getUserId());
        when(userClient.getUserById(orderEntitiesList.get(i).getUserId())).thenReturn(user);
        when(orderMapper.toDto(orderEntitiesList.get(i))).thenReturn(expectedOrderDtos.get(i));
      }

      List<OrderResponseDto> results = orderService.getOrdersByStatuses(statuses);

      assertAll(
          () -> assertNotNull(results),
          () -> assertEquals(orderEntitiesList.size(), results.size())
      );

      for (int i = 0; i < results.size(); i++) {
        assertEquals(expectedOrderDtos.get(i), results.get(i).getOrder());
        assertNotNull(results.get(i).getUser());
      }

      verify(orderDao).getOrdersByStatuses(statuses);
      verify(userClient, times(orderEntitiesList.size())).getUserById(any());
      verify(orderMapper, times(orderEntitiesList.size())).toDto(any(Order.class));
    }

    @Test
    void getOrdersByStatuses_WhenEmptyStatusList_ThenShouldReturnEmptyList() {

      List<String> emptyStatuses = List.of();

      when(orderDao.getOrdersByStatuses(emptyStatuses)).thenReturn(List.of());

      List<OrderResponseDto> results = orderService.getOrdersByStatuses(emptyStatuses);

      assertAll(
          () -> assertNotNull(results),
          () -> assertTrue(results.isEmpty())
      );

      verify(orderDao).getOrdersByStatuses(emptyStatuses);
      verify(userClient, never()).getUserById(any());
    }
  }

  @Nested
  class UpdateOrderTests {

    @Test
    void updateOrder_WhenOrderExists_ThenShouldUpdateOrderStatus() {

      Long orderId = 10L;
      Order existingOrder = orderEntities.get("orderEntity10");
      Order updatedOrder = orderEntities.get("orderEntity10");
      UserDto user = findUserById(existingOrder.getUserId());
      OrderDto expectedOrderDto = orderDtos.get("orderPending");

      when(orderDao.getOrderById(orderId)).thenReturn(Optional.of(existingOrder));
      when(orderDao.updateOrder(existingOrder)).thenReturn(updatedOrder);
      when(userClient.getUserById(existingOrder.getUserId())).thenReturn(user);
      when(orderMapper.toDto(updatedOrder)).thenReturn(expectedOrderDto);

      OrderResponseDto result = orderService.updateOrder(orderId, OrderStatus.COMPLETED);

      assertAll(
          () -> assertNotNull(result),
          () -> assertEquals(expectedOrderDto, result.getOrder()),
          () -> assertEquals(user, result.getUser())
      );

      verify(orderDao).getOrderById(orderId);
      verify(orderDao).updateOrder(existingOrder);
      verify(userClient).getUserById(existingOrder.getUserId());
      verify(orderMapper).toDto(updatedOrder);
    }

    @Test
    void updateOrder_WhenOrderNotExist_ThenThrowException() {

      Long orderId = 999L;

      when(orderDao.getOrderById(orderId)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> orderService.updateOrder(orderId, OrderStatus.COMPLETED))
          .isInstanceOf(OrderNotFoundException.class);

      verify(orderDao).getOrderById(999L);
      verify(orderDao, never()).updateOrder(any());
      verify(userClient, never()).getUserById(any());
    }
  }

  @Nested
  class DeleteOrderTests {

    @Test
    void deleteOrder_WhenOrderExists_ThenDeleteOrder() {

      Long orderId = 10L;
      Order existingOrder = orderEntities.get("orderEntity10");

      when(orderDao.getOrderById(orderId)).thenReturn(Optional.of(existingOrder));

      orderService.deleteOrder(orderId);

      verify(orderDao).getOrderById(orderId);
      verify(orderDao).deleteOrder(orderId);
    }

    @Test
    void deleteOrder_WhenOrderNotExist_ThenThrowException() {

      Long orderId = 999L;

      when(orderDao.getOrderById(orderId)).thenReturn(Optional.empty());

      assertThatThrownBy(() -> orderService.deleteOrder(orderId))
          .isInstanceOf(OrderNotFoundException.class);

      verify(orderDao).getOrderById(999L);
      verify(orderDao, never()).deleteOrder(any());
    }
  }
}