package by.aliyeva.ecommerce.kafka.consumer;

import by.aliyeva.ecommerce.kafka.event.PaymentCreatedEvent;
import by.aliyeva.ecommerce.model.enums.OrderStatus;
import by.aliyeva.ecommerce.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentConsumer {

  private final OrderService orderService;

  @KafkaListener(topics = "payment-topic", groupId = "order-service-group")
  public void consumePaymentCreatedEvent(PaymentCreatedEvent event) {
    if ("SUCCESS".equalsIgnoreCase(event.getStatus())) {
      orderService.updateOrderStatus(Long.parseLong(event.getOrderId()), OrderStatus.PROCESSING);
    } else {
      orderService.updateOrderStatus(Long.parseLong(event.getOrderId()), OrderStatus.CANCELLED);
    }
  }
}
