package by.aliyeva.ecommerce.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.annotation.DirtiesContext.ClassMode.BEFORE_CLASS;

import com.fasterxml.jackson.core.type.TypeReference;
import by.aliyeva.ecommerce.dto.CardInfoCreateUpdateDto;
import by.aliyeva.ecommerce.dto.CardInfoReadDto;
import by.aliyeva.ecommerce.dto.UserCreateUpdateDto;
import by.aliyeva.ecommerce.dto.UserReadDto;
import by.aliyeva.ecommerce.entity.CardInfo;
import by.aliyeva.ecommerce.repository.CardInfoRepository;
import by.aliyeva.ecommerce.repository.UserRepository;
import by.aliyeva.ecommerce.service.CardInfoService;
import by.aliyeva.ecommerce.service.UserService;
import by.aliyeva.ecommerce.util.TestDataLoader;
import by.aliyeva.ecommerce.util.TestUsersGenerator;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.test.annotation.DirtiesContext;

@DirtiesContext(classMode = BEFORE_CLASS)
public class CardInfoIntegrationTest extends AbstractIntegrationTest{

  @Autowired
  private CardInfoService cardInfoService;

  @Autowired
  private CardInfoRepository cardInfoRepository;

  @Autowired
  private UserService userService;

  @Autowired
  private UserRepository userRepository;

  private UserReadDto user1;
  private Map<String, CardInfoCreateUpdateDto> cardCreateUpdateDTOs;

  @BeforeEach
  void init() {
    cardCreateUpdateDTOs = TestDataLoader.loadTestData(
        "card-info-create-update-dto.json",
        new TypeReference<>() {}
    );

    UserCreateUpdateDto userDto1 = TestUsersGenerator.generateUserCreateUpdateDTO(1);
    userDto1.setEmail("user1@example.com");
    user1 = userService.createUser(userDto1);
  }

  @Test
  void createCard_WhenUserExists_ThenCardCreatedAndUserCacheEvicted() {
    userService.getUserById(user1.getId());
    Cache cache = cacheManager.getCache("users");
    assertThat(Objects.requireNonNull(cache).get(user1.getId())).isNotNull();

    CardInfoCreateUpdateDto cardDto = cardCreateUpdateDTOs.get("validCreate");
    cardDto.setUserId(user1.getId());

    CardInfoReadDto createdCard = cardInfoService.createCard(cardDto);

    assertThat(cardInfoRepository.existsById(createdCard.getId())).isTrue();
    assertThat(cardInfoRepository.findByNumber(cardDto.getNumber())).isPresent();

    assertThat(userRepository.existsById(user1.getId())).isTrue();

    assertThat(cache.get(user1.getId())).isNull();
  }

  @Test
  void updateCard_WhenCardExists_ThenCardUpdatedAndUserCacheEvicted() {
    CardInfoCreateUpdateDto initialCardDto = cardCreateUpdateDTOs.get("validCreate");
    initialCardDto.setUserId(user1.getId());
    CardInfoReadDto existingCard = cardInfoService.createCard(initialCardDto);

    userService.getUserById(user1.getId());
    Cache cache = cacheManager.getCache("users");
    assertThat(Objects.requireNonNull(cache).get(user1.getId())).isNotNull();

    CardInfoCreateUpdateDto updateDto = cardCreateUpdateDTOs.get("validUpdate");
    updateDto.setUserId(user1.getId());

    CardInfoReadDto updatedCard = cardInfoService.updateCard(existingCard.getId(), updateDto);

    assertThat(cardInfoRepository.findById(existingCard.getId()))
        .isPresent()
        .get()
        .extracting(CardInfo::getHolder)
        .isEqualTo("UPDATED HOLDER NAME");

    assertThat(cache.get(user1.getId())).isNull();

    assertThat(updatedCard.getHolder()).isEqualTo("UPDATED HOLDER NAME");
    assertThat(updatedCard.getExpirationDate()).isEqualTo(java.time.LocalDate.of(2029, 12, 31));
  }

  @Test
  void deleteCard_WhenCardExists_ThenCardDeletedAndUserCacheEvicted() {
    CardInfoCreateUpdateDto cardToDeleteDto = cardCreateUpdateDTOs.get("validCreate");
    cardToDeleteDto.setUserId(user1.getId());
    CardInfoReadDto cardToDelete = cardInfoService.createCard(cardToDeleteDto);

    userService.getUserById(user1.getId());
    Cache cache = cacheManager.getCache("users");
    assertThat(Objects.requireNonNull(cache).get(user1.getId())).isNotNull();

    assertThat(cardInfoRepository.existsById(cardToDelete.getId())).isTrue();

    cardInfoService.deleteCard(cardToDelete.getId());

    assertThat(cardInfoRepository.existsById(cardToDelete.getId())).isFalse();
    assertThat(cardInfoRepository.findByNumber(cardToDelete.getNumber())).isEmpty();

    assertThat(cache.get(user1.getId())).isNull();

    assertThat(userRepository.existsById(user1.getId())).isTrue();
  }
}

