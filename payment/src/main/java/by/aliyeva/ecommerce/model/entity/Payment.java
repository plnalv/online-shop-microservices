package by.aliyeva.ecommerce.model.entity;

import by.aliyeva.ecommerce.model.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Document(collection = "payments")
public class Payment {

  @Id
  private String id;

  @Field("order_id")
  private String orderId;

  @Field("user_id")
  private String userId;

  private PaymentStatus status;

  private LocalDateTime timestamp;

  @Field("payment_amount")
  private BigDecimal amount;

}