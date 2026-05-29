package by.aliyeva.ecommerce.service.client;

import by.aliyeva.ecommerce.dto.UserInfoResponse;
import by.aliyeva.ecommerce.dto.UserInfoRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class UserClient {

  private final RestTemplate restTemplate;

  @Value("${user.service.user-url}")
  private String USER_URL;

  @Value("${internal.service.secret}")
  private String INTERNAL_SECRET;

  public Long createUser(UserInfoRequest userInfo) {
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.set("X-Internal-Secret", INTERNAL_SECRET);

    HttpEntity<UserInfoRequest> requestEntity = new HttpEntity<>(userInfo, headers);

    ResponseEntity<UserInfoResponse> response = restTemplate.exchange(
        USER_URL + "/api/users",
        HttpMethod.POST,
        requestEntity,
        UserInfoResponse.class
    );

    return response.getBody().getId();
  }

  public void deleteUser(Long userId) {
    HttpHeaders headers = new HttpHeaders();
    headers.set("X-Internal-Secret", INTERNAL_SECRET);

    HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

    restTemplate.exchange(
        USER_URL + "/api/users/" + userId,
        HttpMethod.DELETE,
        requestEntity,
        Void.class
    );
  }
}
