package by.aliyeva.ecommerce.client;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
@RequiredArgsConstructor
public class UserClient {

  private final RestTemplate restTemplate;

  @Value("${user.service.user-url}")
  private String USER_URL;

  public UserDto getUserByEmail(String email) {
    HttpEntity<Void> requestEntity = new HttpEntity<>(buildAuthHeaders());
    ResponseEntity<UserDto> response = restTemplate.exchange(
        USER_URL + "/search?email=" + email,
        HttpMethod.GET,
        requestEntity,
        UserDto.class
    );

    return response.getBody();
  }

  public UserDto getUserById(Long userId) {
    HttpEntity<Void> requestEntity = new HttpEntity<>(buildAuthHeaders());
    ResponseEntity<UserDto> response = restTemplate.exchange(
        USER_URL + "/" + userId,
        HttpMethod.GET,
        requestEntity,
        UserDto.class
    );

    return response.getBody();
  }

  private HttpHeaders buildAuthHeaders() {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);

    ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    if (requestAttributes != null) {
      String token = requestAttributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
      if (token != null && !token.isBlank()) {
        headers.set(HttpHeaders.AUTHORIZATION, token);
      }
    }

    return headers;
  }
}
