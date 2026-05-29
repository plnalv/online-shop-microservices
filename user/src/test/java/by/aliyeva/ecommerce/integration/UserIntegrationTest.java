package by.aliyeva.ecommerce.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.annotation.DirtiesContext.ClassMode.BEFORE_CLASS;

import by.aliyeva.ecommerce.dto.UserCreateUpdateDto;
import by.aliyeva.ecommerce.dto.UserReadDto;
import by.aliyeva.ecommerce.exception.DuplicateResourceException;
import by.aliyeva.ecommerce.exception.ResourceNotFoundException;
import by.aliyeva.ecommerce.repository.UserRepository;
import by.aliyeva.ecommerce.service.UserService;
import by.aliyeva.ecommerce.util.TestUsersGenerator;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.test.annotation.DirtiesContext;

@DirtiesContext(classMode = BEFORE_CLASS)
public class UserIntegrationTest extends AbstractIntegrationTest{

  @Autowired
  private UserService userService;

  @Autowired
  private UserRepository userRepository;

  @Test
  void createUser_WhenValidUser_ThenCreateAndCacheUser() {
    UserCreateUpdateDto userDto = TestUsersGenerator.generateUserCreateUpdateDTO(1);
    userDto.setEmail("unique@example.com");

    UserReadDto savedUser = userService.createUser(userDto);

    assertThat(userRepository.existsById(savedUser.getId())).isTrue();
    assertThat(userRepository.findByEmail("unique@example.com")).isPresent();

    Cache cache = cacheManager.getCache("users");
    assertThat(cache).isNotNull();

    UserReadDto cachedUser = cache.get(savedUser.getId(), UserReadDto.class);

    assertThat(cachedUser).isNotNull();
    assertThat(cachedUser.getEmail()).isEqualTo("unique@example.com");
  }

  @Test
  void createUser_WithDuplicateEmail_ShouldThrowException() {
    UserCreateUpdateDto userDto = TestUsersGenerator.generateUserCreateUpdateDTO(1);
    userDto.setEmail("duplicate@example.com");
    userService.createUser(userDto);

    assertThrows(DuplicateResourceException.class, () -> {
      userService.createUser(userDto);
    });

    assertThat(userRepository.findByEmail("duplicate@example.com")).isPresent();
    assertThat(userRepository.findAll()).hasSize(1);
  }

  @Test
  void updateUser_WhenUserExists_ThenUpdateDatabaseAndCache() {
    UserCreateUpdateDto userDto = TestUsersGenerator.generateUserCreateUpdateDTO(1);
    userDto.setEmail("old@example.com");
    UserReadDto savedUser = userService.createUser(userDto);

    userService.getUserById(savedUser.getId());
    Cache cache = cacheManager.getCache("users");

    UserReadDto cachedUserBefore = Objects.requireNonNull(cache).get(savedUser.getId(), UserReadDto.class);
    assertThat(cachedUserBefore).isNotNull();
    assertThat(cachedUserBefore.getEmail()).isEqualTo("old@example.com");

    UserCreateUpdateDto updateDto = TestUsersGenerator.generateUserCreateUpdateDTO(1);
    updateDto.setEmail("new@example.com");
    UserReadDto updatedUser = userService.updateUser(savedUser.getId(), updateDto);

    assertThat(userRepository.findByEmail("new@example.com")).isPresent();
    assertThat(userRepository.findByEmail("old@example.com")).isEmpty();

    UserReadDto cachedUserAfter = cache.get(updatedUser.getId(), UserReadDto.class);
    assertThat(cachedUserAfter).isNotNull();
    assertThat(cachedUserAfter.getEmail()).isEqualTo("new@example.com");
  }

  @Test
  void deleteUser_WhenUserExists_ThenRemoveFromDatabaseAndCache() {
    UserCreateUpdateDto userDto = TestUsersGenerator.generateUserCreateUpdateDTO(1);
    userDto.setEmail("todelete@example.com");
    UserReadDto savedUser = userService.createUser(userDto);

    userService.getUserById(savedUser.getId());

    userService.deleteUser(savedUser.getId());

    assertThat(userRepository.existsById(savedUser.getId())).isFalse();
    assertThat(userRepository.findByEmail("todelete@example.com")).isEmpty();

    Cache cache = cacheManager.getCache("users");
    assertThat(Objects.requireNonNull(cache).get(savedUser.getId())).isNull();

    assertThrows(ResourceNotFoundException.class, () -> {
      userService.getUserById(savedUser.getId());
    });
  }
}

