package by.aliyeva.ecommerce.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import by.aliyeva.ecommerce.dto.UserCreateUpdateDto;
import by.aliyeva.ecommerce.dto.UserReadDto;
import by.aliyeva.ecommerce.entity.User;
import by.aliyeva.ecommerce.exception.DuplicateResourceException;
import by.aliyeva.ecommerce.exception.ResourceNotFoundException;
import by.aliyeva.ecommerce.mapper.UserMapper;
import by.aliyeva.ecommerce.repository.UserRepository;
import by.aliyeva.ecommerce.util.TestUsersGenerator;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class UserServiceUnitTest {

  @Mock
  private UserRepository userRepository;

  @Mock
  private UserMapper userMapper;

  @InjectMocks
  private UserService userService;

  private User user;
  private UserCreateUpdateDto userCreateUpdateDto;
  private UserReadDto userReadDto;

  @BeforeEach
  void init() {
    user = new User(1111L, "Polina", "Aliyeva", LocalDate.of(2005, 4, 18), "polina@example.com", List.of());

    userCreateUpdateDto = new UserCreateUpdateDto();
    userCreateUpdateDto.setName("Polina");
    userCreateUpdateDto.setSurname("Aliyeva");
    userCreateUpdateDto.setBirthDate(LocalDate.of(2005, 4, 18));
    userCreateUpdateDto.setEmail("polina@example.com");

    userReadDto = new UserReadDto();
    userReadDto.setId(1111L);
    userReadDto.setName("Polina");
    userReadDto.setSurname("Aliyeva");
    userReadDto.setEmail("polina@example.com");
  }

  @Test
  void createUser_WhenEmailUnique_ThenUserCreated() {
    when(userRepository.findByEmail(userCreateUpdateDto.getEmail())).thenReturn(Optional.empty());
    when(userMapper.toEntity(userCreateUpdateDto)).thenReturn(user);
    when(userRepository.save(user)).thenReturn(user);
    when(userMapper.toDto(user)).thenReturn(userReadDto);

    UserReadDto result = userService.createUser(userCreateUpdateDto);

    assertThat(result).isEqualTo(userReadDto);
    verify(userRepository).findByEmail("polina@example.com");
    verify(userRepository).save(user);
    verify(userMapper).toDto(user);
  }

  @Test
  void createUser_WhenDuplicateEmail_ThenThrowsException() {
    when(userRepository.findByEmail(userCreateUpdateDto.getEmail())).thenReturn(Optional.of(user));

    assertThatThrownBy(() -> userService.createUser(userCreateUpdateDto))
        .isInstanceOf(DuplicateResourceException.class);

    verify(userRepository, never()).save(any());
  }

  @Test
  void getUserById_WhenUserExists_ThenReturnsUser() {
    when(userRepository.findById(1111L)).thenReturn(Optional.of(user));
    when(userMapper.toDto(user)).thenReturn(userReadDto);

    UserReadDto result = userService.getUserById(1111L);

    assertThat(result).isEqualTo(userReadDto);
  }

  @Test
  void getUserById_WhenUserNotFound_ThenThrowsException() {
    when(userRepository.findById(9999L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> userService.getUserById(9999L))
        .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void getUserByEmail_WhenUserExists_ThenReturnsUser() {
    when(userRepository.findByEmail("polina@example.com")).thenReturn(Optional.of(user));
    when(userMapper.toDto(user)).thenReturn(userReadDto);

    UserReadDto result = userService.getUserByEmail("polina@example.com");

    assertThat(result).isEqualTo(userReadDto);
  }

  @Test
  void getUserByEmail_WhenUserNotFound_ThenThrowsException() {
    when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> userService.getUserByEmail("notfound@example.com"))
        .isInstanceOf(ResourceNotFoundException.class);
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 1, 3, 5, 10})
  void getAllUsers_WithDifferentUserCounts_ThenReturnsCorrectNumberOfUsers(int userCount) {
    List<User> users = TestUsersGenerator.generateUsers(userCount);
    List<UserReadDto> expectedDTOs = TestUsersGenerator.generateUserReadDTOs(userCount);

    when(userRepository.findAll()).thenReturn(users);
    for (int i = 0; i < userCount; i++) {
      when(userMapper.toDto(users.get(i))).thenReturn(expectedDTOs.get(i));
    }

    List<UserReadDto> result = userService.getAllUsers();

    assertThat(result).hasSize(userCount);
    if (userCount > 0) {
      assertThat(result.getFirst().getId()).isEqualTo(1L);
      assertThat(result.get(userCount - 1).getId()).isEqualTo((long) userCount);
    } else {
      assertThat(result).isEmpty();
    }
    verify(userRepository).findAll();
  }

  @Test
  void getUsersByIds_WhenMultipleUsers_ThenReturnsUsers() {
    List<Long> ids = List.of(2L, 3L, 5L);
    List<User> users = TestUsersGenerator.generateUsers(5);
    List<User> filteredUsers = List.of(users.get(1), users.get(2), users.get(4));
    List<UserReadDto> expectedDTOs = List.of(
        TestUsersGenerator.generateUserReadDTOs(2).get(1),
        TestUsersGenerator.generateUserReadDTOs(3).get(2),
        TestUsersGenerator.generateUserReadDTOs(5).get(4)
    );

    when(userRepository.findAllById(ids)).thenReturn(filteredUsers);
    for (int i = 0; i < 3; i++) {
      when(userMapper.toDto(filteredUsers.get(i))).thenReturn(expectedDTOs.get(i));
    }

    List<UserReadDto> result = userService.getUsersByIds(ids);

    assertThat(result).hasSize(3);
    assertThat(result).extracting(UserReadDto::getId)
        .containsExactly(2L, 3L, 5L);
    verify(userRepository).findAllById(ids);
  }

  @Test
  void getUsersByIds_WhenEmptyList_ThenReturnsEmptyList() {
    List<Long> ids = List.of();
    when(userRepository.findAllById(ids)).thenReturn(List.of());

    List<UserReadDto> result = userService.getUsersByIds(ids);

    assertThat(result).isEmpty();
    verify(userRepository).findAllById(ids);
  }

  @Test
  void updateUser_WhenMultipleUsersExist_ThenUpdatesCorrectUser() {
    int totalUsers = 5;
    Long userIdToUpdate = 3L;
    List<User> allUsers = TestUsersGenerator.generateUsers(totalUsers);
    User userToUpdate = allUsers.get(2);

    UserCreateUpdateDto updateDto = TestUsersGenerator.generateUserCreateUpdateDTO(3);
    User updatedUser = new User(userIdToUpdate,
        "UpdatedUser3", "UpdatedSurname3", LocalDate.of(2000, 1, 1),
        "updated3@example.com", List.of());
    UserReadDto updatedDto = new UserReadDto();
    updatedDto.setId(userIdToUpdate);
    updatedDto.setName("UpdatedUser3");
    updatedDto.setEmail("updated3@example.com");

    when(userRepository.findById(userIdToUpdate)).thenReturn(Optional.of(userToUpdate));
    when(userRepository.findByEmail("updated3@example.com")).thenReturn(Optional.empty());
    when(userRepository.save(userToUpdate)).thenReturn(updatedUser);
    when(userMapper.toDto(updatedUser)).thenReturn(updatedDto);

    UserReadDto result = userService.updateUser(userIdToUpdate, updateDto);

    assertThat(result.getId()).isEqualTo(userIdToUpdate);
    assertThat(result.getName()).isEqualTo("UpdatedUser3");
    assertThat(result.getEmail()).isEqualTo("updated3@example.com");

    verify(userRepository).findById(userIdToUpdate);
    verify(userRepository, never()).findById(1L);
    verify(userRepository, never()).findById(2L);
  }

  @Test
  void updateUser_WhenEmailConflictWithOtherUserInList_ThenThrowsException() {
    List<User> users = TestUsersGenerator.generateUsers(3);
    User userToUpdate = users.get(0);
    User otherUser = users.get(1);

    UserCreateUpdateDto updateDto = TestUsersGenerator.generateUserCreateUpdateDTO(1);
    updateDto.setEmail("user2@example.com");

    when(userRepository.findById(1L)).thenReturn(Optional.of(userToUpdate));
    when(userRepository.findByEmail("user2@example.com")).thenReturn(Optional.of(otherUser));

    assertThatThrownBy(() -> userService.updateUser(1L, updateDto))
        .isInstanceOf(DuplicateResourceException.class);

    verify(userRepository, never()).save(any());
  }

  @Test
  void deleteUser_success() {
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));

    userService.deleteUser(1L);

    verify(userRepository).delete(user);
  }

  @Test
  void deleteUser_notFound_throwsException() {
    when(userRepository.findById(1L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> userService.deleteUser(1L))
        .isInstanceOf(ResourceNotFoundException.class);

    verify(userRepository, never()).delete(any());
  }
}
