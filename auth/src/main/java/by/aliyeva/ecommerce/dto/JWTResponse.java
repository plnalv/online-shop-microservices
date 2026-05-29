package by.aliyeva.ecommerce.dto;

public record JWTResponse (
    String accessToken,
    String refreshToken
) {
}
