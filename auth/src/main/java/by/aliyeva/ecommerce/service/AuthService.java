package by.aliyeva.ecommerce.service;

import by.aliyeva.ecommerce.dao.UserCredentialsDAO;
import by.aliyeva.ecommerce.dto.JWTResponse;
import by.aliyeva.ecommerce.dto.UserCredentialsRequest;
import by.aliyeva.ecommerce.dto.UserRegistrationRequest;
import by.aliyeva.ecommerce.exception.DuplicateUserException;
import by.aliyeva.ecommerce.exception.InvalidCredsException;
import by.aliyeva.ecommerce.exception.InvalidTokenException;
import by.aliyeva.ecommerce.exception.RegistrationException;
import by.aliyeva.ecommerce.model.UserCredentials;
import by.aliyeva.ecommerce.service.client.UserClient;
import by.aliyeva.ecommerce.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final UserCredentialsDAO userCredentialsDAO;
  private final JWTService jwtService;

  private final UserClient userClient;

  @Transactional
  public void register(UserRegistrationRequest request){
    if (userCredentialsDAO.findByLogin(request.getCredentials().getLogin()).isPresent()) {
      throw new DuplicateUserException("User with login already exists");
    }

    Long userId = null;

    try {
      userId = userClient.createUser(request.getUserInfo());

      String hashedPassword = PasswordUtil.hashPassword(request.getCredentials().getPassword());

      UserCredentials credentials = new UserCredentials();
      credentials.setUserId(userId);
      credentials.setLogin(request.getCredentials().getLogin());
      credentials.setPasswordHash(hashedPassword);

      userCredentialsDAO.save(credentials);
    } catch (Exception e) {

      if (userId != null) {
        userClient.deleteUser(userId);
      }

      throw new RegistrationException("Registration failed: " + e.getMessage());
    }
  }

  public void saveCredentials(UserCredentialsRequest saveRequest){
    if (userCredentialsDAO.findByLogin(saveRequest.getLogin()).isPresent()) {
      throw new DuplicateUserException("User with login already exists");
    }

    String hashedPassword = PasswordUtil.hashPassword(saveRequest.getPassword());

    UserCredentials credentials = new UserCredentials();
    credentials.setLogin(saveRequest.getLogin());
    credentials.setPasswordHash(hashedPassword);

    userCredentialsDAO.save(credentials);
  }

  public JWTResponse login(UserCredentialsRequest loginRequest) {
    UserCredentials userCredentials = userCredentialsDAO.findByLogin(loginRequest.getLogin())
        .filter(cred -> PasswordUtil.verifyPassword(loginRequest.getPassword(), cred.getPasswordHash()))
        .orElseThrow(() -> new InvalidCredsException("Invalid login or password"));

    String accessToken = jwtService.generateAccessToken(userCredentials.getLogin());
    String refreshToken = jwtService.generateRefreshToken(userCredentials.getLogin());

    return new JWTResponse(accessToken, refreshToken);
  }

  public JWTResponse refreshToken(String refreshToken) {
    if(!jwtService.validateToken(refreshToken)){
      throw new InvalidTokenException("Invalid refresh token");
    }
    String login = jwtService.getLoginFromToken(refreshToken);
    String newJwtToken = jwtService.generateAccessToken(login);

    return new JWTResponse(newJwtToken, refreshToken);
  }

  public boolean validateToken(String token) {
    return jwtService.validateToken(token);
  }
}
