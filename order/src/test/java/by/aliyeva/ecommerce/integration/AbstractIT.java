package by.aliyeva.ecommerce.integration;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@Transactional
abstract class AbstractIT {

  private static final String POSTGRES_IMAGE = "postgres:15-alpine";

  @Container
  @ServiceConnection
  static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
      DockerImageName.parse(POSTGRES_IMAGE)
  ).withDatabaseName("testdb")
      .withUsername("test")
      .withPassword("test");

  protected static WireMockServer wireMockServer;

  @BeforeAll
  static void beforeAll() {
    wireMockServer = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
    wireMockServer.start();
  }

  @AfterAll
  static void afterAll() {
    if (wireMockServer != null) {
      wireMockServer.stop();
    }
  }

  @DynamicPropertySource
  static void registerProperties(DynamicPropertyRegistry registry) {
    registry.add("user.service.user-url", () -> "http://localhost:" + wireMockServer.port() + "/users");
    registry.add("auth.service.validate-url", () -> "http://localhost:" + wireMockServer.port() + "/auth/validate");
  }
}
