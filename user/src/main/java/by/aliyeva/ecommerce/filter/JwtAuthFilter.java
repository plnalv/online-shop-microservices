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

  @Value("${internal.service.secret}")
  private String INTERNAL_SECRET;

  @Override
  protected void doFilterInternal(
      @NonNull HttpServletRequest request,
      @NonNull HttpServletResponse response,
      @NonNull FilterChain filterChain
  ) throws ServletException, IOException {

    String path = request.getServletPath();
    String method = request.getMethod();

//    if (("POST".equals(method) && "/api/users".equals(path)) ||
//        ("DELETE".equals(method) && path.startsWith("/api/users/"))) {
//      filterChain.doFilter(request, response);
//      return;
//    }

    if (path.startsWith("/actuator/")) {
      filterChain.doFilter(request, response);
      return;
    }

    String secretHeader = request.getHeader("X-Internal-Secret");
    if (INTERNAL_SECRET.equals(secretHeader)) {
      UsernamePasswordAuthenticationToken auth =
          new UsernamePasswordAuthenticationToken("internal-service", null,
              List.of(new SimpleGrantedAuthority("ROLE_INTERNAL")));
      SecurityContextHolder.getContext().setAuthentication(auth);
      filterChain.doFilter(request, response);
      return;
    }

    if (("POST".equals(method) && "/api/users".equals(path)) ||
        ("DELETE".equals(method) && path.startsWith("/api/users/"))) {
      response.setStatus(SC_UNAUTHORIZED);
      return;
    }

    String header = request.getHeader(AUTHORIZATION);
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
            new UsernamePasswordAuthenticationToken("authenticated", null, List.of(new SimpleGrantedAuthority("ROLE_USER")));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
      } else {
        response.setStatus(SC_UNAUTHORIZED);
      }
    } catch (Exception exp) {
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

