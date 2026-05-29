package by.aliyeva.ecommerce.controller;

import by.aliyeva.ecommerce.dto.JWTResponse;
import by.aliyeva.ecommerce.dto.RefreshTokenRequest;
import by.aliyeva.ecommerce.dto.TokenValidationRequest;
import by.aliyeva.ecommerce.dto.UserCredentialsRequest;
import by.aliyeva.ecommerce.dto.UserRegistrationRequest;
import by.aliyeva.ecommerce.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

  private final AuthService authService;

  @PostMapping("/register")
  public ResponseEntity<Void> register(@RequestBody @Valid UserRegistrationRequest request){
    authService.register(request);
    return ResponseEntity.ok().build();
  }

  @PostMapping("/login")
  public ResponseEntity<JWTResponse> login(@RequestBody @Valid UserCredentialsRequest request) {
    return ResponseEntity.ok(authService.login(request));
  }

  @PostMapping("/refresh")
  public ResponseEntity<JWTResponse> refreshToken(@RequestBody @Valid RefreshTokenRequest token) {
    return ResponseEntity.ok(authService.refreshToken(token.getRefreshToken()));
  }

  @PostMapping("/validate")
  public ResponseEntity<Boolean> validateToken(@RequestBody @Valid TokenValidationRequest token) {
    return ResponseEntity.ok(authService.validateToken(token.getAccessToken()));
  }
}
