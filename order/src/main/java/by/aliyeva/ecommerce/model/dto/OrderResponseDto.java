package by.aliyeva.ecommerce.model.dto;

import by.aliyeva.ecommerce.client.UserDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponseDto {

  private OrderDto order;

  private UserDto user;
}
