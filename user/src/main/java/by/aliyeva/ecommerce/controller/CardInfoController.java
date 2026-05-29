package by.aliyeva.ecommerce.controller;

import by.aliyeva.ecommerce.dto.CardInfoCreateUpdateDto;
import by.aliyeva.ecommerce.dto.CardInfoReadDto;
import by.aliyeva.ecommerce.service.CardInfoService;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardInfoController {
  private final CardInfoService cardInfoService;

  @PostMapping
  public ResponseEntity<CardInfoReadDto> createCard(@RequestBody @Valid CardInfoCreateUpdateDto dto) {
    return ResponseEntity.ok(cardInfoService.createCard(dto));
  }

  @GetMapping("/{card-id}")
  public ResponseEntity<CardInfoReadDto> getCardById(@PathVariable("card-id") Long id) {
    return ResponseEntity.ok(cardInfoService.getCardById(id));
  }

  @GetMapping
  public ResponseEntity<List<CardInfoReadDto>> getAllCards() {
    return ResponseEntity.ok(cardInfoService.getAllCards());
  }

  @GetMapping("user/{user-id}")
  public ResponseEntity<List<CardInfoReadDto>> getCardsByUserId(@PathVariable("user-id") Long userId) {
    return ResponseEntity.ok(cardInfoService.getCardsByUserId(userId));
  }

  @PutMapping("/{card-id}")
  public ResponseEntity<CardInfoReadDto> updateCard(
      @PathVariable("card-id") Long id,
      @RequestBody @Valid CardInfoCreateUpdateDto dto
  ) {
    return ResponseEntity.ok(cardInfoService.updateCard(id, dto));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
    cardInfoService.deleteCard(id);
    return ResponseEntity.noContent().build();
  }
}

