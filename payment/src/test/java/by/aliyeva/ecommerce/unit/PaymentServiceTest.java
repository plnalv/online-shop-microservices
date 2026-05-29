package by.aliyeva.ecommerce.unit;

import com.fasterxml.jackson.core.type.TypeReference;
import by.aliyeva.ecommerce.kafka.event.PaymentCreatedEvent;
import by.aliyeva.ecommerce.kafka.producer.PaymentProducer;
import by.aliyeva.ecommerce.mapper.PaymentMapper;
import by.aliyeva.ecommerce.model.dto.PaymentDto;
import by.aliyeva.ecommerce.model.entity.Payment;
import by.aliyeva.ecommerce.model.enums.PaymentStatus;
import by.aliyeva.ecommerce.repository.PaymentDao;
import by.aliyeva.ecommerce.service.PaymentService;
import by.aliyeva.ecommerce.service.client.RandomNumClient;
import by.aliyeva.ecommerce.util.TestDataLoader;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

  @Mock
  private PaymentDao paymentDao;

  @Mock
  private PaymentMapper paymentMapper;

  @Mock
  private RandomNumClient randomNumClient;

  @Mock
  private PaymentProducer paymentProducer;

  @InjectMocks
  private PaymentService paymentService;

  private Map<String, PaymentDto> paymentDtos;
  private Map<String, Payment> paymentEntities;
  private Map<String, List<Payment>> paymentLists;

  @BeforeEach
  void init() {
    paymentDtos = TestDataLoader.loadTestData("payments-dtos.json",
        new TypeReference<Map<String, PaymentDto>>() {});

    paymentEntities = TestDataLoader.loadTestData("payments-entities.json",
        new TypeReference<Map<String, Payment>>() {});

    paymentLists = TestDataLoader.loadTestData("payments-lists.json",
        new TypeReference<Map<String, List<Payment>>>() {});
  }

  @Nested
  class CreatePaymentTests {

    @Test
    void createPayment_WhenValidPaymentDto_ThenShouldCreatePayment() {
      PaymentDto paymentDto = paymentDtos.get("newPayment");
      Payment paymentEntity = paymentEntities.get("newPaymentEntity");
      Payment savedPayment = paymentEntities.get("paymentEntity1");
      PaymentStatus expectedStatus = PaymentStatus.SUCCESS;

      PaymentDto expectedPaymentDto = paymentDtos.get("paymentSuccess");

      when(paymentMapper.toEntity(paymentDto)).thenReturn(paymentEntity);
      when(randomNumClient.determinePaymentStatus()).thenReturn(expectedStatus);
      when(paymentDao.createPayment(any(Payment.class))).thenReturn(savedPayment);
      when(paymentMapper.toDto(any(Payment.class))).thenReturn(expectedPaymentDto);

      PaymentDto result = paymentService.createPayment(paymentDto);

      assertAll(
          () -> assertNotNull(result),
          () -> assertEquals(paymentDtos.get("paymentSuccess"), result)
      );

      verify(paymentMapper).toEntity(paymentDto);
      verify(randomNumClient).determinePaymentStatus();
      verify(paymentDao).createPayment(any(Payment.class));
      verify(paymentMapper, times(2)).toDto(any(Payment.class));
      verify(paymentProducer).sendPaymentCreatedEvent(any(PaymentCreatedEvent.class));
    }
  }

  @Nested
  class GetPaymentsByOrderIdTests {

    @Test
    void getPaymentsByOrderId_WhenPaymentsExist_ThenShouldReturnPayments() {
      String orderId = "order-123";
      List<Payment> payments = paymentLists.get("paymentsForOrder123");
      List<PaymentDto> expectedDtos = Arrays.asList(
          paymentDtos.get("paymentSuccess"),
          paymentDtos.get("paymentFailed")
      );

      when(paymentDao.getPaymentsByOrderId(orderId)).thenReturn(payments);
      when(paymentMapper.toDto(payments.get(0))).thenReturn(expectedDtos.get(0));
      when(paymentMapper.toDto(payments.get(1))).thenReturn(expectedDtos.get(1));

      List<PaymentDto> result = paymentService.getPaymentsByOrderId(orderId);

      assertAll(
          () -> assertNotNull(result),
          () -> assertEquals(2, result.size()),
          () -> assertEquals(expectedDtos.get(0), result.get(0)),
          () -> assertEquals(expectedDtos.get(1), result.get(1))
      );

      verify(paymentDao).getPaymentsByOrderId(orderId);
      verify(paymentMapper, times(2)).toDto(any(Payment.class));
    }

    @Test
    void getPaymentsByOrderId_WhenNoPayments_ThenShouldReturnEmptyList() {
      String orderId = "non-existent-order";

      when(paymentDao.getPaymentsByOrderId(orderId)).thenReturn(List.of());

      List<PaymentDto> result = paymentService.getPaymentsByOrderId(orderId);

      assertAll(
          () -> assertNotNull(result),
          () -> assertThat(result).isEmpty()
      );

      verify(paymentDao).getPaymentsByOrderId(orderId);
      verify(paymentMapper, never()).toDto(any(Payment.class));
    }
  }

  @Nested
  class GetPaymentsByUserIdTests {

    @Test
    void getPaymentsByUserId_WhenPaymentsExist_ThenShouldReturnPayments() {
      String userId = "user-456";
      List<Payment> payments = paymentLists.get("paymentsForUser456");
      List<PaymentDto> expectedDtos = Arrays.asList(
          paymentDtos.get("paymentSuccess"),
          paymentDtos.get("paymentFailed")
      );

      when(paymentDao.getPaymentsByUserId(userId)).thenReturn(payments);
      when(paymentMapper.toDto(payments.get(0))).thenReturn(expectedDtos.get(0));
      when(paymentMapper.toDto(payments.get(1))).thenReturn(expectedDtos.get(1));

      List<PaymentDto> result = paymentService.getPaymentsByUserId(userId);

      assertAll(
          () -> assertNotNull(result),
          () -> assertEquals(2, result.size()),
          () -> assertEquals(expectedDtos.get(0), result.get(0)),
          () -> assertEquals(expectedDtos.get(1), result.get(1))
      );

      verify(paymentDao).getPaymentsByUserId(userId);
      verify(paymentMapper, times(2)).toDto(any(Payment.class));
    }
  }

  @Nested
  class GetPaymentsByStatusesTests {

    @Test
    void getPaymentsByStatuses_WhenSuccessStatus_ThenShouldReturnSuccessPayments() {
      List<PaymentStatus> statuses = List.of(PaymentStatus.SUCCESS);
      List<Payment> payments = paymentLists.get("successPayments");

      when(paymentDao.getPaymentsByStatuses(statuses)).thenReturn(payments);
      when(paymentMapper.toDto(any(Payment.class))).thenReturn(paymentDtos.get("paymentSuccess"));

      List<PaymentDto> result = paymentService.getPaymentsByStatuses(statuses);

      assertAll(
          () -> assertNotNull(result),
          () -> assertEquals(2, result.size()),
          () -> assertEquals(PaymentStatus.SUCCESS, result.get(0).getStatus()),
          () -> assertEquals(PaymentStatus.SUCCESS, result.get(1).getStatus())
      );

      verify(paymentDao).getPaymentsByStatuses(statuses);
      verify(paymentMapper, times(2)).toDto(any(Payment.class));
    }

    @Test
    void getPaymentsByStatuses_WhenFailedStatus_ThenShouldReturnFailedPayments() {
      List<PaymentStatus> statuses = List.of(PaymentStatus.FAILED);
      List<Payment> payments = paymentLists.get("failedPayments");

      when(paymentDao.getPaymentsByStatuses(statuses)).thenReturn(payments);
      when(paymentMapper.toDto(any(Payment.class))).thenReturn(paymentDtos.get("paymentFailed"));

      List<PaymentDto> result = paymentService.getPaymentsByStatuses(statuses);

      assertAll(
          () -> assertNotNull(result),
          () -> assertEquals(2, result.size()),
          () -> assertEquals(PaymentStatus.FAILED, result.get(0).getStatus()),
          () -> assertEquals(PaymentStatus.FAILED, result.get(1).getStatus())
      );

      verify(paymentDao).getPaymentsByStatuses(statuses);
      verify(paymentMapper, times(2)).toDto(any(Payment.class));
    }

    @Test
    void getPaymentsByStatuses_WhenMultipleStatuses_ThenShouldReturnFilteredPayments() {
      List<PaymentStatus> statuses = Arrays.asList(PaymentStatus.SUCCESS, PaymentStatus.FAILED);
      List<Payment> allPayments = Arrays.asList(
          paymentEntities.get("paymentEntity1"),
          paymentEntities.get("paymentEntity2")
      );

      when(paymentDao.getPaymentsByStatuses(statuses)).thenReturn(allPayments);
      when(paymentMapper.toDto(any(Payment.class))).thenReturn(paymentDtos.get("paymentSuccess"));

      List<PaymentDto> result = paymentService.getPaymentsByStatuses(statuses);

      assertAll(
          () -> assertNotNull(result),
          () -> assertEquals(2, result.size())
      );

      verify(paymentDao).getPaymentsByStatuses(statuses);
      verify(paymentMapper, times(2)).toDto(any(Payment.class));
    }

    @Test
    void getPaymentsByStatuses_WhenEmptyStatusList_ThenShouldReturnAllPayments() {
      List<PaymentStatus> statuses = List.of();
      List<Payment> allPayments = Arrays.asList(
          paymentEntities.get("paymentEntity1"),
          paymentEntities.get("paymentEntity2")
      );

      when(paymentDao.getPaymentsByStatuses(statuses)).thenReturn(allPayments);
      when(paymentMapper.toDto(any(Payment.class))).thenReturn(paymentDtos.get("paymentSuccess"));

      List<PaymentDto> result = paymentService.getPaymentsByStatuses(statuses);

      assertAll(
          () -> assertNotNull(result),
          () -> assertEquals(2, result.size())
      );

      verify(paymentDao).getPaymentsByStatuses(statuses);
      verify(paymentMapper, times(2)).toDto(any(Payment.class));
    }
  }

  @Nested
  class GetTotalSumTests {

    @Test
    void getTotalSum_WhenPeriodProvided_ThenShouldReturnCorrectSum() {
      LocalDateTime startDate = LocalDateTime.of(2024, 1, 15, 0, 0);
      LocalDateTime endDate = LocalDateTime.of(2024, 1, 17, 23, 59);
      BigDecimal expectedTotal = new BigDecimal("375.75");

      when(paymentDao.getTotalSumOfPaymentsForPeriod(startDate, endDate)).thenReturn(expectedTotal);

      BigDecimal result = paymentService.getTotalSum(startDate, endDate);

      assertAll(
          () -> assertNotNull(result),
          () -> assertEquals(0, expectedTotal.compareTo(result))
      );

      verify(paymentDao).getTotalSumOfPaymentsForPeriod(startDate, endDate);
    }

    @Test
    void getTotalSum_WhenNoPaymentsInPeriod_ThenShouldReturnZero() {
      LocalDateTime startDate = LocalDateTime.of(2025, 1, 1, 0, 0);
      LocalDateTime endDate = LocalDateTime.of(2025, 1, 31, 23, 59);
      BigDecimal expectedTotal = BigDecimal.ZERO;

      when(paymentDao.getTotalSumOfPaymentsForPeriod(startDate, endDate)).thenReturn(expectedTotal);

      BigDecimal result = paymentService.getTotalSum(startDate, endDate);

      assertAll(
          () -> assertNotNull(result),
          () -> assertEquals(0, expectedTotal.compareTo(result))
      );

      verify(paymentDao).getTotalSumOfPaymentsForPeriod(startDate, endDate);
    }
  }
}
