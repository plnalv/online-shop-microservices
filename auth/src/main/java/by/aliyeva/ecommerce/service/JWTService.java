package by.aliyeva.ecommerce.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import javax.crypto.SecretKey;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JWTService {

  @Value("${security.jwt.secret_key}")
  private String secretKey;

  @Value("${security.jwt.access_token_expiration}")
  private Long accessTokenExpiration;

  @Value("${security.jwt.refresh_token_expiration}")
  private Long refreshTokenExpiration;

  public String generateAccessToken(String login) {
    return Jwts.builder()
        .subject(login)
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + accessTokenExpiration))
        .signWith(getSignKey())
        .compact();
  }

  public String generateRefreshToken(String login) {
    return Jwts.builder()
        .subject(login)
        .issuedAt(new Date())
        .expiration(new Date(System.currentTimeMillis() + refreshTokenExpiration))
        .signWith(getSignKey())
        .compact();
  }

  public boolean validateToken(String token) {
    try {
      Jwts.parser()
          .verifyWith(getSignKey())
          .build()
          .parseSignedClaims(token)
          .getPayload();
      return true;
    } catch (Exception exp){
      return false;
    }
  }

  public String getLoginFromToken(String token) {
    Claims claims = Jwts.parser()
        .verifyWith(getSignKey())
        .build()
        .parseSignedClaims(token)
        .getPayload();
    return claims.getSubject();
  }

  private SecretKey getSignKey() {
    byte[] keyBytes = Decoders.BASE64.decode(secretKey);
    return Keys.hmacShaKeyFor(keyBytes);
  }
}
