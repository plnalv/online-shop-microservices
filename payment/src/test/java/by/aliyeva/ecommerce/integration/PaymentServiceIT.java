package by.aliyeva.ecommerce.integration;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.fasterxml.jackson.core.type.TypeReference;
import by.aliyeva.ecommerce.integration.config.TestConfig;
import by.aliyeva.ecommerce.kafka.producer.PaymentProducer;
import by.aliyeva.ecommerce.model.dto.PaymentDto;
import by.aliyeva.ecommerce.model.entity.Payment;
import by.aliyeva.ecommerce.model.enums.PaymentStatus;
import by.aliyeva.ecommerce.service.PaymentService;
import by.aliyeva.ecommerce.util.TestDataLoader;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@DataMongoTest
@Import(TestConfig.class)
@ActiveProfiles("test")
public class PaymentServiceIT extends AbstractIT {

  @Autowired
  private PaymentService paymentService;

  @Autowired
  private MongoTemplate mongoTemplate;

  @MockitoBean
  private PaymentProducer paymentProducer;

  private Map<String, PaymentDto> paymentDtos;

  @BeforeEach
  void setup() {
    paymentDtos = TestDataLoader.loadTestData("payments-dtos.json",
        new TypeReference<Map<String, PaymentDto>>() {});
    mongoTemplate.dropCollection("payments");
    wireMockServer.resetAll();
  }

  @Nested
  class CreatePaymentTests {

    @ParameterizedTest
    @CsvSource({
        "42, SUCCESS",
        "41, FAILED",
        "100, SUCCESS",
        "99, FAILED",
        "0, SUCCESS"
    })
    void createPayment_WhenExternalServiceIsUnavailable_ThenSetCorrectStatus(
        int externalServiceResponse, PaymentStatus expectedStatus
    ) {

      wireMockServer.stubFor(get(urlPathEqualTo("/integers"))
          .willReturn(aResponse()
              .withStatus(200)
              .withBody(String.valueOf(externalServiceResponse))));

      PaymentDto newPayment = paymentDtos.get("newPayment");

      PaymentDto response = paymentService.createPayment(newPayment);

      assertAll(
          () -> assertThat(response).isNotNull(),
          () -> assertThat(response.getStatus()).isEqualTo(expectedStatus),
          () -> assertThat(response.getAmount()).isEqualByComparingTo(BigDecimal.valueOf(150))
      );

      wireMockServer.verify(1, getRequestedFor(urlPathEqualTo("/integers")));

      Mockito.verify(paymentProducer, Mockito.times(1))
          .sendPaymentCreatedEvent(Mockito.argThat(event ->
              expectedStatus.name().equals(event.getStatus())));
    }

    @Test
    void createPayment_WhenExternalServiceIsUnavailable_ThenSaveFailedPayment() {
      wireMockServer.stubFor(get(urlPathEqualTo("/integers"))
          .willReturn(aResponse().withStatus(500)));

      PaymentDto newPayment = paymentDtos.get("newPayment");

      PaymentDto response = paymentService.createPayment(newPayment);

      assertThat(response.getStatus()).isEqualTo(PaymentStatus.FAILED);
    }
  }

  @Nested
  class GetPaymentsTestsWhenEmptyList {

    @Test
    void getPaymentsByOrderId_WhenOrderNotExists_ThenReturnEmptyList() {
      List<PaymentDto> payments = paymentService.getPaymentsByOrderId("non-existent-order");

      assertThat(payments).isEmpty();
    }

    @Test
    void getPaymentsByUserId_WhenOrderNotExists_ThenReturnEmptyList() {
      List<PaymentDto> payments = paymentService.getPaymentsByUserId("non-existent-user");

      assertThat(payments).isEmpty();
    }

    @Test
    void getPaymentsByStatuses_WhenOrderNotExists_ThenReturnEmptyList() {
      List<PaymentDto> payments = paymentService.getPaymentsByStatuses(List.of());

      assertThat(payments).isEmpty();
    }
  }

  @Nested
  class GetPaymentsTests {

    @BeforeEach
    void prepareData() {
      Map<String, List<PaymentDto>> paymentLists = TestDataLoader.loadTestData(
          "payments-lists.json",
          new TypeReference<Map<String, List<PaymentDto>>>() {}
      );

      List<Payment> payments = paymentLists.values().stream()
          .flatMap(List::stream)
          .distinct()
          .map(dto -> new Payment(
              dto.getId(),
              dto.getOrderId(),
              dto.getUserId(),
              dto.getStatus(),
              dto.getTimestamp(),
              dto.getAmount()
          ))
          .toList();

      mongoTemplate.insertAll(payments);
    }

    @Test
    void getPaymentsByOrderId_WhenOrdersExist_ThenReturnPaymentsForOrder() {
      var result = paymentService.getPaymentsByOrderId("order-123");

      assertThat(result)
          .hasSize(2)
          .extracting(PaymentDto::getOrderId)
          .containsOnly("order-123");
    }

    @Test
    void getPaymentsByUserId_WhenOrdersExist_ThenReturnPaymentsForUser() {
      var result = paymentService.getPaymentsByUserId("user-456");

      assertThat(result)
          .hasSize(3)
          .extracting(PaymentDto::getUserId)
          .containsOnly("user-456");
    }

    @Test
    void getPaymentsByStatuses_WhenOrdersExist_ThenReturnFilteredPayments() {
      var result = paymentService.getPaymentsByStatuses(List.of(PaymentStatus.SUCCESS));

      assertThat(result)
          .hasSize(2)
          .allMatch(p -> p.getStatus() == PaymentStatus.SUCCESS);
    }
  }
}
