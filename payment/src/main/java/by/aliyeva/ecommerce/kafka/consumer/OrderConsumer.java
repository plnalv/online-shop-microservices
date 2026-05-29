package by.aliyeva.ecommerce.kafka.consumer;

import by.aliyeva.ecommerce.kafka.event.OrderCreatedEvent;
import by.aliyeva.ecommerce.model.dto.PaymentDto;
import by.aliyeva.ecommerce.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderConsumer {

  private final PaymentService paymentService;

  @KafkaListener(topics = "order-topic", groupId = "payment-service-group")
  public void consumeOrderCreatedEvent(OrderCreatedEvent event) {
    PaymentDto paymentDto = new PaymentDto();
    paymentDto.setOrderId(event.getOrderId().toString());
    paymentDto.setUserId(event.getUserId().toString());
    paymentDto.setAmount(event.getTotalAmount());

    paymentService.createPayment(paymentDto);
  }
}

