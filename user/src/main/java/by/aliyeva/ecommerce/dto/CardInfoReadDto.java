package by.aliyeva.ecommerce.dto;

import java.time.LocalDate;
import lombok.Data;

@Data
public class CardInfoReadDto {

  private Long id;

  private Long userId;

  private String number;

  private String holder;

  private LocalDate expirationDate;
}

