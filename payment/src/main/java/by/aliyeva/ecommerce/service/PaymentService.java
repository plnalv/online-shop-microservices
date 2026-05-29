package by.aliyeva.ecommerce.service;

import by.aliyeva.ecommerce.kafka.event.PaymentCreatedEvent;
import by.aliyeva.ecommerce.kafka.producer.PaymentProducer;
import by.aliyeva.ecommerce.mapper.PaymentMapper;
import by.aliyeva.ecommerce.model.dto.PaymentDto;
import by.aliyeva.ecommerce.model.entity.Payment;
import by.aliyeva.ecommerce.model.enums.PaymentStatus;
import by.aliyeva.ecommerce.repository.PaymentDao;
import by.aliyeva.ecommerce.service.client.RandomNumClient;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {

  private final PaymentDao paymentDao;
  private final PaymentMapper paymentMapper;
  private final RandomNumClient randomNumClient;
  private final PaymentProducer paymentProducer;

  public PaymentDto createPayment(PaymentDto paymentDto) {
    Payment payment = paymentMapper.toEntity(paymentDto);
    PaymentStatus status = randomNumClient.determinePaymentStatus();
    payment.setStatus(status);
    payment.setTimestamp(LocalDateTime.now());

    paymentDao.createPayment(payment);

    PaymentDto savedPayment = paymentMapper.toDto(payment);
    PaymentCreatedEvent event = new PaymentCreatedEvent(
        savedPayment.getId(),
        savedPayment.getOrderId(),
        savedPayment.getStatus().name()
    );
    paymentProducer.sendPaymentCreatedEvent(event);

    return paymentMapper.toDto(payment);
  }

  public List<PaymentDto> getPaymentsByOrderId(String orderId) {
    return paymentDao.getPaymentsByOrderId(orderId).stream()
        .map(paymentMapper::toDto)
        .toList();
  }

  public List<PaymentDto> getPaymentsByUserId(String userId) {
    return paymentDao.getPaymentsByUserId(userId).stream()
        .map(paymentMapper::toDto)
        .toList();
  }

  public List<PaymentDto> getPaymentsByStatuses(List<PaymentStatus> statuses) {
    return paymentDao.getPaymentsByStatuses(statuses).stream()
        .map(paymentMapper::toDto)
        .toList();
  }

  public BigDecimal getTotalSum(LocalDateTime startDate, LocalDateTime endDate) {
    return paymentDao.getTotalSumOfPaymentsForPeriod(startDate, endDate);
  }

}
