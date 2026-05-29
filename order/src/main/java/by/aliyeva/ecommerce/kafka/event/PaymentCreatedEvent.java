package by.aliyeva.ecommerce.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentCreatedEvent {

  private String paymentId;

  private String orderId;

  private String status;
}
