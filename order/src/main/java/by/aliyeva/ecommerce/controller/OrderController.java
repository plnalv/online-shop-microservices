package by.aliyeva.ecommerce.controller;

import by.aliyeva.ecommerce.model.dto.OrderDto;
import by.aliyeva.ecommerce.model.dto.OrderResponseDto;
import by.aliyeva.ecommerce.model.enums.OrderStatus;
import by.aliyeva.ecommerce.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

  private final OrderService orderService;

  @PostMapping
  public ResponseEntity<OrderResponseDto> createOrder(@RequestBody @Valid OrderDto dto) {
    return ResponseEntity.ok(orderService.createOrder(dto));
  }

  @GetMapping("/{id}")
  public ResponseEntity<OrderResponseDto> getOrderById(@PathVariable Long id) {
    return ResponseEntity.ok(orderService.getOrderById(id));
  }

  @GetMapping("/by-ids")
  public ResponseEntity<List<OrderResponseDto>> getOrdersByIds(@RequestParam List<Long> ids) {
    return ResponseEntity.ok(orderService.getOrdersByIds(ids));
  }

  @GetMapping("/by-statuses")
  public ResponseEntity<List<OrderResponseDto>> getOrdersByStatuses(@RequestParam List<String> statuses) {
    return ResponseEntity.ok(orderService.getOrdersByStatuses(statuses));
  }

  @PutMapping("/{id}")
  public ResponseEntity<OrderResponseDto> updateOrder(
      @PathVariable Long id,
      @RequestParam OrderStatus status
  ) {
    return ResponseEntity.ok(orderService.updateOrder(id, status));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
    orderService.deleteOrder(id);
    return ResponseEntity.noContent().build();
  }
}
