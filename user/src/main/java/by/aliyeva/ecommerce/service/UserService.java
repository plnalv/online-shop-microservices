package by.aliyeva.ecommerce.service;

import by.aliyeva.ecommerce.dto.UserCreateUpdateDto;
import by.aliyeva.ecommerce.dto.UserReadDto;
import by.aliyeva.ecommerce.entity.User;
import by.aliyeva.ecommerce.exception.DuplicateResourceException;
import by.aliyeva.ecommerce.exception.ResourceNotFoundException;
import by.aliyeva.ecommerce.mapper.UserMapper;
import by.aliyeva.ecommerce.repository.UserRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository userRepository;
  private final UserMapper userMapper;

  @Transactional
  @CachePut(value = "users", key = "#result.id")
  public UserReadDto createUser(UserCreateUpdateDto userCreateUpdateDto) {
    if (userRepository.findByEmail(userCreateUpdateDto.getEmail()).isPresent()) {
      throw new DuplicateResourceException("User with email " + userCreateUpdateDto.getEmail() + " already exists");
    }

    User user = userMapper.toEntity(userCreateUpdateDto);
    User savedUser = userRepository.save(user);

    return userMapper.toDto(savedUser);
  }

  @Transactional(readOnly = true)
  @Cacheable(value = "users", key = "#id")
  public UserReadDto getUserById(Long id) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User with id " + id + " not found"));

    return userMapper.toDto(user);
  }

  @Transactional(readOnly = true)
  public UserReadDto getUserByEmail(String email) {
    User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new ResourceNotFoundException("User with email " + email + " not found"));

    return userMapper.toDto(user);
  }

  @Transactional(readOnly = true)
  public List<UserReadDto> getAllUsers() {
    return userRepository.findAll().stream()
        .map(userMapper::toDto)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<UserReadDto> getUsersByIds(List<Long> ids) {
    return userRepository.findAllById(ids).stream()
        .map(userMapper::toDto)
        .toList();
  }

  @Transactional
  @CachePut(value = "users", key = "#id")
  public UserReadDto updateUser(Long id, UserCreateUpdateDto userCreateUpdateDto) {
    User currentUser = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User with id " + id + " not found"));

    if (!currentUser.getEmail().equals(userCreateUpdateDto.getEmail()) &&
        userRepository.findByEmail(userCreateUpdateDto.getEmail()).isPresent()) {
      throw new DuplicateResourceException("User with email " + userCreateUpdateDto.getEmail() + " already exists");
    }

    userMapper.updateEntity(userCreateUpdateDto, currentUser);

    User updatedUser = userRepository.save(currentUser);

    return userMapper.toDto(updatedUser);
  }

  @Transactional
  @CacheEvict(value = "users", key = "#id")
  public void deleteUser(Long id) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User with id " + id + " not found."));

    userRepository.delete(user);
  }
}
