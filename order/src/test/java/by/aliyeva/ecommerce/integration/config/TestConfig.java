package by.aliyeva.ecommerce.integration.config;

import by.aliyeva.ecommerce.client.UserClient;
import by.aliyeva.ecommerce.config.RestTemplateConfig;
import by.aliyeva.ecommerce.kafka.producer.OrderProducer;
import by.aliyeva.ecommerce.mapper.ItemRowMapper;
import by.aliyeva.ecommerce.mapper.OrderItemMapper;
import by.aliyeva.ecommerce.mapper.OrderItemMapperImpl;
import by.aliyeva.ecommerce.mapper.OrderItemRowMapper;
import by.aliyeva.ecommerce.mapper.OrderMapper;
import by.aliyeva.ecommerce.mapper.OrderMapperImpl;
import by.aliyeva.ecommerce.mapper.OrderRowMapper;
import by.aliyeva.ecommerce.repository.ItemDao;
import by.aliyeva.ecommerce.repository.OrderDao;
import by.aliyeva.ecommerce.repository.OrderItemDao;
import by.aliyeva.ecommerce.repository.impl.ItemDaoImpl;
import by.aliyeva.ecommerce.repository.impl.OrderDaoImpl;
import by.aliyeva.ecommerce.repository.impl.OrderItemDaoImpl;
import by.aliyeva.ecommerce.service.OrderService;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.client.RestTemplate;

@TestConfiguration
@Import(RestTemplateConfig.class)
public class TestConfig {

  @Bean
  public OrderRowMapper orderRowMapper() {
    return new OrderRowMapper();
  }

  @Bean
  public OrderItemRowMapper orderItemRowMapper() {
    return new OrderItemRowMapper();
  }

  @Bean
  public ItemRowMapper itemRowMapper() {
    return new ItemRowMapper();
  }

  @Bean
  public ItemDao itemDao(JdbcTemplate jdbcTemplate, ItemRowMapper itemRowMapper) {
    return new ItemDaoImpl(jdbcTemplate, itemRowMapper);
  }

  @Bean
  public OrderItemDao orderItemDao(JdbcTemplate jdbcTemplate, OrderItemRowMapper orderItemRowMapper) {
    return new OrderItemDaoImpl(jdbcTemplate, orderItemRowMapper);
  }

  @Bean
  public OrderDao orderDao(JdbcTemplate jdbcTemplate, OrderRowMapper orderRowMapper, OrderItemDao orderItemDao) {
    return new OrderDaoImpl(jdbcTemplate, (OrderItemDaoImpl) orderItemDao, orderRowMapper);
  }

  @Bean
  public OrderMapper orderMapper() {
    return new OrderMapperImpl();
  }

  @Bean
  public OrderItemMapper orderItemMapper() {
    return new OrderItemMapperImpl();
  }

  @Bean
  public UserClient userClient(RestTemplate restTemplate) {
    return new UserClient(restTemplate);
  }

  @Bean
  public KafkaTemplate<String, Object> kafkaTemplate() {
    return Mockito.mock(KafkaTemplate.class);
  }

  @Bean
  public OrderProducer orderProducer(KafkaTemplate<String, Object> kafkaTemplate) {
    return new OrderProducer(kafkaTemplate);
  }

  @Bean
  public OrderService orderService(OrderDao orderDao, OrderMapper orderMapper, UserClient userClient, ItemDao itemDao, OrderProducer orderProducer) {
    return new OrderService(orderDao, orderMapper, userClient, itemDao, orderProducer);
  }
}

