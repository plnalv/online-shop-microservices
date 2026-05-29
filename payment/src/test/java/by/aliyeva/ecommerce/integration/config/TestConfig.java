package by.aliyeva.ecommerce.integration.config;

import by.aliyeva.ecommerce.config.RestTemplateConfig;
import by.aliyeva.ecommerce.kafka.producer.PaymentProducer;
import by.aliyeva.ecommerce.mapper.PaymentMapper;
import by.aliyeva.ecommerce.mapper.PaymentMapperImpl;
import by.aliyeva.ecommerce.repository.PaymentDao;
import by.aliyeva.ecommerce.repository.impl.PaymentDaoImpl;
import by.aliyeva.ecommerce.service.PaymentService;
import by.aliyeva.ecommerce.service.client.RandomNumClient;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.client.RestTemplate;

@TestConfiguration
@Import(RestTemplateConfig.class)
public class TestConfig {

  @Bean
  public PaymentMapper paymentMapper() {
    return new PaymentMapperImpl();
  }

  @Bean
  public PaymentDao paymentDao(MongoTemplate mongoTemplate) {
    return new PaymentDaoImpl(mongoTemplate);
  }

  @Bean
  public RandomNumClient randomNumClient(RestTemplate restTemplate) {
    return new RandomNumClient(restTemplate);
  }

  @Bean
  public KafkaTemplate<String, Object> kafkaTemplate() {
    return Mockito.mock(KafkaTemplate.class);
  }

  @Bean
  public PaymentProducer paymentProducer(KafkaTemplate<String, Object> kafkaTemplate) {
    return new PaymentProducer(kafkaTemplate);
  }

  @Bean
  public PaymentService paymentService(
      PaymentDao paymentDao,
      PaymentMapper paymentMapper,
      RandomNumClient randomNumClient,
      PaymentProducer paymentProducer
  ) {
    return new PaymentService(paymentDao, paymentMapper, randomNumClient, paymentProducer);
  }
}

