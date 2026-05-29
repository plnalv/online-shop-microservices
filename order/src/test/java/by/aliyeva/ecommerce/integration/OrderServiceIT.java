package by.aliyeva.ecommerce.integration;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.core.type.TypeReference;
import by.aliyeva.ecommerce.client.UserDto;
import by.aliyeva.ecommerce.exception.OrderNotFoundException;
import by.aliyeva.ecommerce.integration.config.TestConfig;
import by.aliyeva.ecommerce.model.dto.OrderDto;
import by.aliyeva.ecommerce.model.dto.OrderResponseDto;
import by.aliyeva.ecommerce.model.enums.OrderStatus;
import by.aliyeva.ecommerce.service.OrderService;
import by.aliyeva.ecommerce.util.TestDataLoader;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;

@JdbcTest
@Import(TestConfig.class)
public class OrderServiceIT extends AbstractIT {

  @Autowired
  private OrderService orderService;

  private Map<String, OrderDto> orderDtos;

  @BeforeEach
  void init() {
    orderDtos = TestDataLoader.loadTestData("order-dtos.json", new TypeReference<Map<String, OrderDto>>() {});

    wireMockServer.stubFor(post(urlEqualTo("/auth/validate"))
        .willReturn(okJson("true")));

    wireMockServer.stubFor(get(urlPathEqualTo("/users/search"))
        .withQueryParam("email", equalTo("test1@example.com"))
        .willReturn(okJson("{ \"id\": 1, \"name\": \"testName\", \"surname\": \"testSurname\", \"email\": \"test1@example.com\"}")));

    wireMockServer.stubFor(get(urlPathEqualTo("/users/1"))
        .willReturn(okJson("{ \"id\": 1, \"name\": \"testName\", \"surname\": \"testSurname\", \"email\": \"test1@example.com\"}")));

    wireMockServer.stubFor(get(urlPathEqualTo("/users/search"))
        .withQueryParam("email", equalTo("test2@example.com"))
        .willReturn(okJson("{ \"id\": 2, \"name\": \"testName\", \"surname\": \"testSurname\", \"email\": \"test2@example.com\"}")));

    wireMockServer.stubFor(get(urlPathEqualTo("/users/2"))
        .willReturn(okJson("{ \"id\": 2, \"name\": \"testName\", \"surname\": \"testSurname\", \"email\": \"test2@example.com\"}")));
  }

  @Nested
  class CreateOrder {

    @Test
    void createOrder_WhenValidUser_ThenSaveOrder() {
      OrderDto orderDto = orderDtos.get("order1IT");

      OrderResponseDto response = orderService.createOrder(orderDto);

      assertAll(
          () -> assertThat(response).isNotNull(),
          () -> assertThat(response.getUser().getEmail()).isEqualTo("test1@example.com"),
          () -> assertThat(response.getOrder().getOrderItems()).hasSize(2),
          () -> assertThat(response.getOrder().getStatus()).isEqualTo(OrderStatus.PENDING),
          () -> assertThat(response.getOrder().getCreationDate()).isNotNull()
      );

      wireMockServer.verify(getRequestedFor(urlPathEqualTo("/users/search"))
          .withQueryParam("email", equalTo("test1@example.com")));
    }
  }

  @Nested
  class GetOrderById {

    @Test
    void getOrderById_WhenOrderExists_ThenReturnOrderInfo() {
      OrderDto orderDto = orderDtos.get("order1IT");
      OrderResponseDto createdOrder = orderService.createOrder(orderDto);
      Long orderId = createdOrder.getOrder().getId();

      OrderResponseDto response = orderService.getOrderById(orderId);

      assertAll(
          () -> assertThat(response).isNotNull(),
          () -> assertThat(response.getUser().getEmail()).isEqualTo("test1@example.com"),
          () -> assertThat(response.getOrder().getId().equals(orderId))
      );

      wireMockServer.verify(getRequestedFor(urlEqualTo("/users/1")));
    }

    @Test
    void getOrderById_WhenOrderNotExists_ThenThrowException() {
      Long nonExistentOrderId = 999L;

      assertThrows(OrderNotFoundException.class,
          () -> orderService.getOrderById(nonExistentOrderId));
    }
  }

  @Nested
  class GetOrdersByIds {

    @Test
    void getOrdersByIds_WhenOrdersExist_ThenReturnListOfOrders() {
      OrderDto order1 = orderDtos.get("order1IT");
      OrderResponseDto createdOrder1 = orderService.createOrder(order1);

      OrderDto order2 = orderDtos.get("order2IT");
      OrderResponseDto createdOrder2 = orderService.createOrder(order2);

      List<Long> orderIds = List.of(createdOrder1.getOrder().getId(), createdOrder2.getOrder().getId());

      List<OrderResponseDto> orders = orderService.getOrdersByIds(orderIds);

      assertAll(
          () -> assertThat(orders).hasSize(2),
          () -> assertThat(orders).extracting(OrderResponseDto::getOrder)
              .extracting(OrderDto::getId)
              .containsExactlyInAnyOrder(createdOrder1.getOrder().getId(), createdOrder2.getOrder().getId()),
          () -> assertThat(orders).extracting(OrderResponseDto::getUser)
              .extracting(UserDto::getEmail)
              .containsExactlyInAnyOrder("test1@example.com", "test2@example.com")
      );

      wireMockServer.verify(getRequestedFor(urlEqualTo("/users/1")));
      wireMockServer.verify(getRequestedFor(urlEqualTo("/users/2")));
    }

    @Test
    void getOrdersByIds_WhenEmptyList_ThenReturnEmptyList() {
      List<OrderResponseDto> orders = orderService.getOrdersByIds(List.of());

      assertThat(orders).isEmpty();
    }
  }

  @Nested
  class GetOrdersByStatuses {

    @Test
    void getOrdersByStatuses_WhenOrdersExist_ThenReturnListOfOrders() {
      OrderDto order1 = orderDtos.get("order1IT");
      orderService.createOrder(order1);

      OrderDto order2 = orderDtos.get("order2IT");
      orderService.createOrder(order2);

      List<String> statuses = List.of("PENDING", "PROCESSING");
      List<OrderResponseDto> orders = orderService.getOrdersByStatuses(statuses);

      assertAll(
          () -> assertThat(orders).isNotEmpty(),
          () -> assertThat(orders).extracting(OrderResponseDto::getOrder)
              .extracting(OrderDto::getStatus)
              .containsOnly(OrderStatus.PENDING),
          () -> assertThat(orders).extracting(OrderResponseDto::getUser)
              .extracting(UserDto::getEmail)
              .containsExactlyInAnyOrder("test1@example.com", "test2@example.com")
      );

      wireMockServer.verify(getRequestedFor(urlEqualTo("/users/1")));
      wireMockServer.verify(getRequestedFor(urlEqualTo("/users/2")));
    }

    @Test
    void getOrdersByIds_WhenEmptyList_ThenReturnEmptyList() {
      List<OrderResponseDto> orders = orderService.getOrdersByStatuses(List.of());

      assertThat(orders).isEmpty();
    }
  }

  @Nested
  class UpdateOrder {

    @Test
    void updateOrder_WhenOrderExist_ThenReturnUpdatedOrder() {
      OrderDto order1 = orderDtos.get("order1IT");
      OrderResponseDto createdOrder = orderService.createOrder(order1);
      Long orderId = createdOrder.getOrder().getId();

      assertThat(createdOrder.getOrder().getStatus()).isEqualTo(OrderStatus.PENDING);

      OrderResponseDto updatedOrder = orderService.updateOrder(orderId, OrderStatus.COMPLETED);

      assertAll(
          () -> assertThat(updatedOrder).isNotNull(),
          () -> assertThat(updatedOrder.getOrder().getId()).isEqualTo(orderId),
          () -> assertThat(updatedOrder.getOrder().getStatus()).isEqualTo(OrderStatus.COMPLETED),
          () -> assertThat(updatedOrder.getUser().getEmail()).isEqualTo("test1@example.com")
      );

      OrderResponseDto foundOrder = orderService.getOrderById(orderId);
      assertThat(foundOrder.getOrder().getStatus()).isEqualTo(OrderStatus.COMPLETED);
    }

    @Test
    void updateOrder_WhenOrderNotExist_ThenThrowException() {
      Long nonExistentOrderId = 999L;

      assertThrows(OrderNotFoundException.class,
          () -> orderService.updateOrder(nonExistentOrderId, OrderStatus.COMPLETED));
    }
  }

  @Nested
  class DeleteOrder {

    @Test
    void deleteOrder_WhenOrderExist_ThenDeleteOrder() {
      OrderDto order1 = orderDtos.get("order1IT");
      OrderResponseDto createdOrder = orderService.createOrder(order1);
      Long orderId = createdOrder.getOrder().getId();

      orderService.deleteOrder(orderId);

      assertThrows(OrderNotFoundException.class,
          () -> orderService.getOrderById(orderId));
    }

    @Test
    void deleteOrder_WhenOrderNotExist_ThenThrowException() {
      Long nonExistentOrderId = 999L;

      assertThrows(OrderNotFoundException.class,
          () -> orderService.deleteOrder(nonExistentOrderId));
    }
  }
}
