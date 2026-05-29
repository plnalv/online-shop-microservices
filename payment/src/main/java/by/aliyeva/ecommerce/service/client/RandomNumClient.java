package by.aliyeva.ecommerce.service.client;

import by.aliyeva.ecommerce.model.enums.PaymentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class RandomNumClient {

  @Value("${external-services.random-number.url}")
  private String RANDOM_URL;

  private final RestTemplate restTemplate;

  public PaymentStatus determinePaymentStatus() {
    try {
      String response = restTemplate.getForObject(RANDOM_URL, String.class);
      int number = Integer.parseInt(response.trim());

      return number % 2 == 0 ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;

    } catch (Exception e) {
      return PaymentStatus.FAILED;
    }
  }
}
