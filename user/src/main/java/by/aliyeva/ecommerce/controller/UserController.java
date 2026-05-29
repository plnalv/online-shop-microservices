package by.aliyeva.ecommerce.controller;

import by.aliyeva.ecommerce.dto.UserCreateUpdateDto;
import by.aliyeva.ecommerce.dto.UserReadDto;
import by.aliyeva.ecommerce.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
  private final UserService userService;

  @PostMapping
  public ResponseEntity<UserReadDto> createUser(@RequestBody @Valid UserCreateUpdateDto dto) {
    return ResponseEntity.ok(userService.createUser(dto));
  }

  @GetMapping("/{user-id}")
  public ResponseEntity<UserReadDto> getUserById(@PathVariable("user-id") Long id) {
    return ResponseEntity.ok(userService.getUserById(id));
  }

  @GetMapping("/search")
  public ResponseEntity<UserReadDto> getUserByEmail(@RequestParam String email) {
    return ResponseEntity.ok(userService.getUserByEmail(email));
  }

  @GetMapping
  public ResponseEntity<List<UserReadDto>> getAllUsers() {
    return ResponseEntity.ok(userService.getAllUsers());
  }

  @PutMapping("/{user-id}")
  public ResponseEntity<UserReadDto> updateUser(
      @PathVariable("user-id") Long id,
      @RequestBody @Valid UserCreateUpdateDto dto
  ) {
    return ResponseEntity.ok(userService.updateUser(id, dto));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
    userService.deleteUser(id);
    return ResponseEntity.noContent().build();
  }
}
