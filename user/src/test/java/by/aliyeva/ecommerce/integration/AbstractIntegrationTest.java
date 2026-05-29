package by.aliyeva.ecommerce.integration;

import by.aliyeva.ecommerce.filter.JwtAuthFilter;
import java.util.Objects;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
@Transactional
public abstract class AbstractIntegrationTest {

  @Autowired
  CacheManager cacheManager;

  @MockitoBean
  private JwtAuthFilter jwtAuthFilter;

  private static final String POSTGRES_IMAGE = "postgres:15-alpine";
  private static final String REDIS_IMAGE = "redis";

  @Container
  @ServiceConnection
  static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
      DockerImageName.parse(POSTGRES_IMAGE)
  ).withDatabaseName("testdb")
      .withUsername("test")
      .withPassword("test");

  @Container
  @ServiceConnection
  static GenericContainer<?> redis = new GenericContainer<>(
      DockerImageName.parse(REDIS_IMAGE)
  ).withExposedPorts(6379);

  @AfterEach
  void cleanUpCache() {
    cacheManager.getCacheNames().stream()
        .map(cacheManager::getCache)
        .filter(Objects::nonNull)
        .forEach(Cache::clear);
  }
}

