package by.aliyeva.ecommerce.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import by.aliyeva.ecommerce.dao.UserCredentialsDAO;
import by.aliyeva.ecommerce.dto.JWTResponse;
import by.aliyeva.ecommerce.dto.UserCredentialsRequest;
import by.aliyeva.ecommerce.exception.DuplicateUserException;
import by.aliyeva.ecommerce.exception.InvalidCredsException;
import by.aliyeva.ecommerce.exception.InvalidTokenException;
import by.aliyeva.ecommerce.model.UserCredentials;
import by.aliyeva.ecommerce.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class AuthServiceUtilTest {

  @Mock
  private UserCredentialsDAO userCredentialsDAO;

  @Mock
  private JWTService jwtService;

  @InjectMocks
  private AuthService authService;

  private UserCredentialsRequest request;

  @BeforeEach
  void init() {
    request = new UserCredentialsRequest();
    request.setLogin("testUser");
    request.setPassword("testPassword");
  }

  @Test
  void saveCredentials_WhenLoginIsUnique_ThenSaveUser() {
    when(userCredentialsDAO.findByLogin("testUser")).thenReturn(Optional.empty());

    authService.saveCredentials(request);

    verify(userCredentialsDAO).findByLogin("testUser");
    verify(userCredentialsDAO).save(any(UserCredentials.class));
  }

  @Test
  void saveCredentials_WhenLoginAlreadyExists_ThenThrowException() {
    UserCredentials existingUser = new UserCredentials();
    existingUser.setLogin("testUser");

    when(userCredentialsDAO.findByLogin("testUser")).thenReturn(Optional.of(existingUser));

    assertThatThrownBy(() -> authService.saveCredentials(request))
        .isInstanceOf(DuplicateUserException.class);

    verify(userCredentialsDAO, never()).save(any());
  }

  @Test
  void login_WhenCredentialsAreValid_ThenReturnTokens() {
    UserCredentials user = new UserCredentials();
    user.setLogin("testUser");
    user.setPasswordHash(PasswordUtil.hashPassword("testPassword"));

    when(userCredentialsDAO.findByLogin("testUser")).thenReturn(Optional.of(user));
    when(jwtService.generateAccessToken("testUser")).thenReturn("access-token");
    when(jwtService.generateRefreshToken("testUser")).thenReturn("refresh-token");

    JWTResponse response = authService.login(request);

    assertAll(
        () -> assertEquals("access-token", response.accessToken()),
        () -> assertEquals("refresh-token", response.refreshToken())
    );

    verify(jwtService).generateAccessToken("testUser");
    verify(jwtService).generateRefreshToken("testUser");
  }

  @Test
  void login_WhenUserNotFound_ThenThrowException() {
    when(userCredentialsDAO.findByLogin("testUser")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> authService.login(request))
        .isInstanceOf(InvalidCredsException.class);

    verify(jwtService, never()).generateAccessToken(any());
  }

  @Test
  void login_WhenPasswordInvalid_ThenThrowException() {
    UserCredentials user = new UserCredentials();
    user.setLogin("testUser");
    user.setPasswordHash(PasswordUtil.hashPassword("correctPassword"));

    when(userCredentialsDAO.findByLogin("testUser")).thenReturn(Optional.of(user));

    assertThatThrownBy(() -> authService.login(request))
        .isInstanceOf(InvalidCredsException.class);

    verify(jwtService, never()).generateAccessToken(any());
  }

  @Test
  void refreshToken_WhenInvalidRefreshToken_ThenThrowsException() {
    String refreshToken = "invalidRefreshToken";

    when(jwtService.validateToken(refreshToken)).thenReturn(false);

    assertThatThrownBy(() -> authService.refreshToken(refreshToken))
        .isInstanceOf(InvalidTokenException.class);

    verify(jwtService, never()).generateAccessToken(any());
  }

  @Test
  void refreshToken_WhenValidRefreshToken_ThenReturnNewTokens() {
    String refreshToken = "validRefreshToken";

    when(jwtService.validateToken(refreshToken)).thenReturn(true);
    when(jwtService.getLoginFromToken(refreshToken)).thenReturn("testUser");
    when(jwtService.generateAccessToken(jwtService.getLoginFromToken(refreshToken))).thenReturn("newAccessToken");

    JWTResponse response = authService.refreshToken(refreshToken);

    assertAll(
        () -> assertEquals("newAccessToken", response.accessToken()),
        () -> assertEquals("validRefreshToken", response.refreshToken())
    );
  }

}