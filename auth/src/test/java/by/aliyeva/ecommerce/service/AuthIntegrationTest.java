package by.aliyeva.ecommerce.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import by.aliyeva.ecommerce.dao.UserCredentialsDAO;
import by.aliyeva.ecommerce.dto.JWTResponse;
import by.aliyeva.ecommerce.dto.UserCredentialsRequest;
import by.aliyeva.ecommerce.exception.DuplicateUserException;
import by.aliyeva.ecommerce.exception.InvalidCredsException;
import by.aliyeva.ecommerce.exception.InvalidTokenException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;

public class AuthIntegrationTest extends AbstractIntegrationTest{
  @Autowired
  private AuthService authService;

  @Autowired
  private UserCredentialsDAO userCredentialsDAO;

  private UserCredentialsRequest request;

  @BeforeEach
  void init() {
    request = new UserCredentialsRequest();
    request.setLogin("test@example.com");
    request.setPassword("testPassword");

    authService.saveCredentials(request);
  }

  @Test
  void saveCredentials_WhenValidCreds_ThenSaveUserCreds() {
    assertThat(userCredentialsDAO.findByLogin("test@example.com")).isPresent();
  }

  @Test
  void saveCredentials_WhenDuplicateCreds_ThenThrowException() {
    assertThrows(DuplicateUserException.class, () -> {
      authService.saveCredentials(request);
    });
  }

  @Test
  void login_WhenValidCreds_ThenReturnTokens() {
    JWTResponse response = authService.login(request);

    assertAll(
        () -> assertNotNull(response.accessToken()),
        () -> assertNotNull(response.refreshToken()),
        () -> assertTrue(authService.validateToken(response.accessToken())),
        () -> assertTrue(authService.validateToken(response.refreshToken()))
    );
  }

  @ParameterizedTest
  @CsvSource({
      "wrongLogin, testPassword",
      "test@example.com, wrongPassword",
      "test@example.com, ''",
      "'', testPassword"
  })
  void login_WhenInvalidCreds_ThenThrowException(String login, String password) {
    UserCredentialsRequest loginRequest = new UserCredentialsRequest();
    loginRequest.setLogin(login);
    loginRequest.setPassword(password);

    assertThrows(InvalidCredsException.class, () -> {
      authService.login(loginRequest);
    });
  }

  @Test
  void refreshToken_WhenInvalidRefreshToken_ThenThrowException() {
    String invalidToken = "wrongtoken";

    assertThrows(InvalidTokenException.class, () -> {
      authService.refreshToken(invalidToken);
    });
  }

  @Test
  void refreshToken_WhenValidRefreshToken_ThenReturnNewAccessToken() throws InterruptedException {
    JWTResponse loginResponse = authService.login(request);

    Thread.sleep(1000);

    JWTResponse refreshResponse = authService.refreshToken(loginResponse.refreshToken());

    assertAll(
        () -> assertNotNull(refreshResponse.accessToken()),
        () -> assertNotNull(refreshResponse.refreshToken()),
        () -> assertTrue(authService.validateToken(refreshResponse.accessToken())),
        () -> assertEquals(loginResponse.refreshToken(), refreshResponse.refreshToken()),
        () -> assertNotEquals(loginResponse.accessToken(), refreshResponse.accessToken())
    );
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "invalid.token.value",
      "",
      "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
      "  ",
      "Bearer token",
      "1234567890"
  })
  void validateToken_WhenInvalidToken_ThenReturnFalse(String invalidToken) {
    boolean isValid = authService.validateToken(invalidToken);

    assertFalse(isValid);
  }

  @Test
  void validateToken_WhenValidToken_ThenReturnTrue() {
    JWTResponse loginResponse = authService.login(request);

    assertTrue(authService.validateToken(loginResponse.accessToken()));
  }

}
