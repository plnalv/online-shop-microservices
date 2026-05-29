package by.aliyeva.ecommerce.dto;

import java.time.LocalDate;
import java.util.List;
import lombok.Data;

@Data
public class UserReadDto {

  private Long id;

  private String name;

  private String surname;

  private LocalDate birthDate;

  private String email;

  private List<CardInfoReadDto> cards;
}

