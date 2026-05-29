package by.aliyeva.ecommerce.filter;

import static jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

  private final RestTemplate restTemplate;

  @Value("${auth.service.validate-url}")
  private String AUTH_SERVICE_VALIDATE_URL;

  @Override
  protected void doFilterInternal(
      @NonNull HttpServletRequest request,
      @NonNull HttpServletResponse response,
      @NonNull FilterChain filterChain
  ) throws ServletException, IOException {

    String path = request.getServletPath();
    if (path.startsWith("/actuator/")) {
      filterChain.doFilter(request, response);
      return;
    }

    final String header = request.getHeader(AUTHORIZATION);
    if (header == null || !header.startsWith("Bearer ")) {
      response.setStatus(SC_UNAUTHORIZED);
      return;
    }

    final String token = header.substring(7);
    try {
      Boolean isValid = restTemplate.postForObject(
          AUTH_SERVICE_VALIDATE_URL,
          new TokenValidationRequest(token),
          Boolean.class
      );

      if (Boolean.TRUE.equals(isValid)){

        UsernamePasswordAuthenticationToken authentication =
            new UsernamePasswordAuthenticationToken(
                "authenticated",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
            );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
      } else {
        response.setStatus(SC_UNAUTHORIZED);
      }
    } catch (Exception e) {
      response.setStatus(SC_UNAUTHORIZED);
    }
  }

  @Getter
  @Setter
  private static class TokenValidationRequest {

    private String accessToken;

    public TokenValidationRequest(String accessToken) {
      this.accessToken = accessToken;
    }
  }
}
