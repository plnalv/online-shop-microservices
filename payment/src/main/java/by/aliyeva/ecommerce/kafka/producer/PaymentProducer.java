package by.aliyeva.ecommerce.kafka.producer;

import by.aliyeva.ecommerce.kafka.event.PaymentCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentProducer {
  private final KafkaTemplate<String, Object> kafkaTemplate;

  public void sendPaymentCreatedEvent(PaymentCreatedEvent event) {
    kafkaTemplate.send("payment-topic", event);
  }
}
