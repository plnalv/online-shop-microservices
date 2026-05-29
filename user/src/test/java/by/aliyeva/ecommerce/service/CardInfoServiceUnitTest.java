package by.aliyeva.ecommerce.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.core.type.TypeReference;
import by.aliyeva.ecommerce.dto.CardInfoCreateUpdateDto;
import by.aliyeva.ecommerce.dto.CardInfoReadDto;
import by.aliyeva.ecommerce.entity.CardInfo;
import by.aliyeva.ecommerce.entity.User;
import by.aliyeva.ecommerce.exception.DuplicateResourceException;
import by.aliyeva.ecommerce.exception.ResourceNotFoundException;
import by.aliyeva.ecommerce.mapper.CardInfoMapper;
import by.aliyeva.ecommerce.repository.CardInfoRepository;
import by.aliyeva.ecommerce.repository.UserRepository;
import by.aliyeva.ecommerce.util.TestDataLoader;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

@ExtendWith(MockitoExtension.class)
public class CardInfoServiceUnitTest {

  @Mock
  private CardInfoRepository cardInfoRepository;

  @Mock
  private UserRepository userRepository;

  @Mock
  private CardInfoMapper cardInfoMapper;

  @Mock
  private CacheManager cacheManager;

  @Mock
  private Cache cache;

  @InjectMocks
  private CardInfoService cardInfoService;

  private User user1, user2;
  private Map<String, CardInfo> cardEntities;
  private Map<String, CardInfoReadDto> cardReadDTOs;
  private Map<String, CardInfoCreateUpdateDto> cardCreateUpdateDTOs;

  @BeforeEach
  void init() {
    user1 = new User(1L, "Polina", "Aliyeva", LocalDate.of(2005, 4, 18), "polina@example.com", List.of());
    user2 = new User(2L, "Yung", "Lean", LocalDate.of(1990, 1, 1), "yung@example.com", List.of());

    cardEntities = TestDataLoader.loadTestData(
        "card-info-entity.json",
        new TypeReference<>() {}
    );
    cardReadDTOs = TestDataLoader.loadTestData(
        "card-info-read-dto.json",
        new TypeReference<>() {}
    );
    cardCreateUpdateDTOs = TestDataLoader.loadTestData(
        "card-info-create-update-dto.json",
        new TypeReference<>() {}
    );

    cardEntities.get("card1").setUser(user1);
    cardEntities.get("card2").setUser(user1);
    cardEntities.get("card3").setUser(user2);
  }

  @Test
  void createCard_WhenValidData_ShouldCreateCard() {
    CardInfoCreateUpdateDto createDto = cardCreateUpdateDTOs.get("validCreate");
    CardInfo cardEntity = cardEntities.get("card1");
    CardInfoReadDto expectedDto = cardReadDTOs.get("cardRead1");

    when(userRepository.findById(1L)).thenReturn(Optional.of(user1));
    when(cardInfoRepository.findByNumber("9999888877776666")).thenReturn(Optional.empty());
    when(cardInfoMapper.toEntity(createDto)).thenReturn(cardEntity);
    when(cardInfoRepository.save(cardEntity)).thenReturn(cardEntity);
    when(cardInfoMapper.toDto(cardEntity)).thenReturn(expectedDto);

    CardInfoReadDto result = cardInfoService.createCard(createDto);

    assertThat(result).isEqualTo(expectedDto);
    verify(userRepository).findById(1L);
    verify(cardInfoRepository).findByNumber("9999888877776666");
    verify(cardInfoRepository).save(cardEntity);
  }

  @Test
  void createCard_WhenUserNotFound_ShouldThrowException() {
    CardInfoCreateUpdateDto createDto = cardCreateUpdateDTOs.get("invalidUserCreate");

    when(userRepository.findById(999L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> cardInfoService.createCard(createDto))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("User with id 999 not found");

    verify(userRepository).findById(999L);
    verify(cardInfoRepository, never()).save(any());
  }

  @Test
  void createCard_WhenCardNumberExists_ShouldThrowException() {
    CardInfoCreateUpdateDto createDto = cardCreateUpdateDTOs.get("duplicateCreate");
    CardInfo existingCard = cardEntities.get("card1");

    when(userRepository.findById(1L)).thenReturn(Optional.of(user1));
    when(cardInfoRepository.findByNumber("1234567890123456")).thenReturn(Optional.of(existingCard));

    assertThatThrownBy(() -> cardInfoService.createCard(createDto))
        .isInstanceOf(DuplicateResourceException.class)
        .hasMessage("Card with number 1234567890123456 already exists");

    verify(userRepository).findById(1L);
    verify(cardInfoRepository).findByNumber("1234567890123456");
    verify(cardInfoRepository, never()).save(any());
  }

  @Test
  void getCardById_WhenCardExists_ShouldReturnCard() {
    CardInfo cardEntity = cardEntities.get("card1");
    CardInfoReadDto expectedDto = cardReadDTOs.get("cardRead1");

    when(cardInfoRepository.findById(1L)).thenReturn(Optional.of(cardEntity));
    when(cardInfoMapper.toDto(cardEntity)).thenReturn(expectedDto);

    CardInfoReadDto result = cardInfoService.getCardById(1L);

    assertThat(result).isEqualTo(expectedDto);
    verify(cardInfoRepository).findById(1L);
  }

  @Test
  void getCardById_WhenCardNotFound_ShouldThrowException() {
    when(cardInfoRepository.findById(999L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> cardInfoService.getCardById(999L))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("Card with id 999 not found");

    verify(cardInfoRepository).findById(999L);
  }

  @Test
  void getCardsByUserId_WhenUserExistsWithCards_ShouldReturnCards() {
    CardInfo card1 = cardEntities.get("card1");
    CardInfo card2 = cardEntities.get("card2");
    CardInfoReadDto dto1 = cardReadDTOs.get("cardRead1");
    CardInfoReadDto dto2 = cardReadDTOs.get("cardRead2");

    when(userRepository.existsById(1L)).thenReturn(true);
    when(cardInfoRepository.findByUserId(1L)).thenReturn(List.of(card1, card2));
    when(cardInfoMapper.toDto(card1)).thenReturn(dto1);
    when(cardInfoMapper.toDto(card2)).thenReturn(dto2);

    List<CardInfoReadDto> result = cardInfoService.getCardsByUserId(1L);

    assertThat(result).hasSize(2);
    assertThat(result).containsExactly(dto1, dto2);
    verify(userRepository).existsById(1L);
    verify(cardInfoRepository).findByUserId(1L);
  }

  @Test
  void getCardsByUserId_WhenUserNotFound_ShouldThrowException() {
    when(userRepository.existsById(999L)).thenReturn(false);

    assertThatThrownBy(() -> cardInfoService.getCardsByUserId(999L))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("User with id 999 not found");

    verify(userRepository).existsById(999L);
    verify(cardInfoRepository, never()).findByUserId(anyLong());
  }

  @Test
  void getAllCards_WhenCardsExist_ShouldReturnAllCards() {
    CardInfo card1 = cardEntities.get("card1");
    CardInfo card2 = cardEntities.get("card2");
    CardInfo card3 = cardEntities.get("card3");
    CardInfoReadDto dto1 = cardReadDTOs.get("cardRead1");
    CardInfoReadDto dto2 = cardReadDTOs.get("cardRead2");
    CardInfoReadDto dto3 = cardReadDTOs.get("cardRead3");

    when(cardInfoRepository.findAll()).thenReturn(List.of(card1, card2, card3));
    when(cardInfoMapper.toDto(card1)).thenReturn(dto1);
    when(cardInfoMapper.toDto(card2)).thenReturn(dto2);
    when(cardInfoMapper.toDto(card3)).thenReturn(dto3);

    List<CardInfoReadDto> result = cardInfoService.getAllCards();

    assertThat(result).hasSize(3);
    verify(cardInfoRepository).findAll();
  }

  @Test
  void updateCard_WhenValidData_ShouldUpdateCard() {
    CardInfo currentCard = cardEntities.get("card1");
    CardInfoCreateUpdateDto updateDto = cardCreateUpdateDTOs.get("validUpdate");
    CardInfoReadDto expectedDto = cardReadDTOs.get("cardRead1");

    when(cardInfoRepository.findById(1L)).thenReturn(Optional.of(currentCard));
    when(cardInfoRepository.save(currentCard)).thenReturn(currentCard);
    when(cardInfoMapper.toDto(currentCard)).thenReturn(expectedDto);

    CardInfoReadDto result = cardInfoService.updateCard(1L, updateDto);

    assertThat(result).isEqualTo(expectedDto);
    verify(cardInfoRepository).findById(1L);
    verify(cardInfoMapper).updateEntity(updateDto, currentCard);
    verify(cardInfoRepository).save(currentCard);
  }

  @Test
  void updateCard_WhenCardNotFound_ShouldThrowException() {
    CardInfoCreateUpdateDto updateDto = cardCreateUpdateDTOs.get("validUpdate");

    when(cardInfoRepository.findById(999L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> cardInfoService.updateCard(999L, updateDto))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("Card with id 999 not found");

    verify(cardInfoRepository).findById(999L);
    verify(cardInfoRepository, never()).save(any());
  }

  @Test
  void deleteCard_WhenCardExists_ShouldDeleteCard() {
    CardInfo card = cardEntities.get("card1");

    when(cardInfoRepository.findById(1L)).thenReturn(Optional.of(card));
    when(cacheManager.getCache("users")).thenReturn(cache);

    cardInfoService.deleteCard(1L);

    verify(cardInfoRepository).findById(1L);
    verify(cardInfoRepository).delete(card);
    verify(cacheManager).getCache("users");
    verify(cache).evict(user1.getId());
  }

  @Test
  void deleteCard_WhenCardNotFound_ShouldThrowException() {
    when(cardInfoRepository.findById(999L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> cardInfoService.deleteCard(999L))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("Card with id 999 not found");

    verify(cardInfoRepository).findById(999L);
    verify(cardInfoRepository, never()).delete(any());
  }
}

