package by.aliyeva.ecommerce.repository;

import by.aliyeva.ecommerce.model.entity.Payment;
import by.aliyeva.ecommerce.model.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface PaymentDao {

  Payment createPayment(Payment payment);

  List<Payment> getPaymentsByOrderId(String orderId);

  List<Payment> getPaymentsByUserId(String userId);

  List<Payment> getPaymentsByStatuses(List<PaymentStatus> statuses);

  BigDecimal getTotalSumOfPaymentsForPeriod(LocalDateTime startDate, LocalDateTime endDate);

}

