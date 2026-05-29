package by.aliyeva.ecommerce.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Data;

@Data
public class UserCreateUpdateDto {

  @NotBlank(message = "Name cannot be blank")
  @Size(max = 50)
  private String name;

  @NotBlank(message = "Surname cannot be blank")
  @Size(max = 50)
  private String surname;

  @NotNull(message = "Birth date cannot be null")
  @PastOrPresent(message = "Birth date must be in the past or present")
  private LocalDate birthDate;

  @NotBlank(message = "Email cannot be blank")
  @Email(message = "Email should be valid", regexp = "^(?=.{1,64}@)[A-Za-z0-9_-]+(\\.[A-Za-z0-9_-]+)*@"
      + "[^-][A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*(\\.[A-Za-z]{2,})$")
  @Size(max = 100)
  private String email;
}

