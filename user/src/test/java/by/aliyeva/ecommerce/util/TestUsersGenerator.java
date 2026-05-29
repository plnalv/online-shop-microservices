package by.aliyeva.ecommerce.util;

import by.aliyeva.ecommerce.dto.UserCreateUpdateDto;
import by.aliyeva.ecommerce.dto.UserReadDto;
import by.aliyeva.ecommerce.entity.User;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TestUsersGenerator {

  public static List<User> generateUsers(int count) {
    List<User> users = new ArrayList<>();
    for (int i = 1; i <= count; i++) {
      User user = new User(
          (long) i,
          "User" + i,
          "Surname" + i,
          LocalDate.of(1990 + (i % 30), 1, 1),
          "user" + i + "@example.com",
          List.of()
      );
      users.add(user);
    }
    return users;
  }

  public static List<UserReadDto> generateUserReadDTOs(int count) {
    List<UserReadDto> DTOs = new ArrayList<>();
    for (int i = 1; i <= count; i++) {
      UserReadDto dto = new UserReadDto();
      dto.setId((long) i);
      dto.setName("User" + i);
      dto.setSurname("Surname" + i);
      dto.setBirthDate(LocalDate.of(1990 + (i % 30), 1, 1));
      dto.setEmail("user" + i + "@example.com");
      dto.setCards(List.of());
      DTOs.add(dto);
    }
    return DTOs;
  }

  public static UserCreateUpdateDto generateUserCreateUpdateDTO(int id) {
    UserCreateUpdateDto dto = new UserCreateUpdateDto();
    dto.setName("UpdatedUser" + id);
    dto.setSurname("UpdatedSurname" + id);
    dto.setBirthDate(LocalDate.of(2000, 1, 1));
    dto.setEmail("updated" + id + "@example.com");
    return dto;
  }
}
