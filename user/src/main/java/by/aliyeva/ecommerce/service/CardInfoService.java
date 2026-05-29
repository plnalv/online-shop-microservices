package by.aliyeva.ecommerce.service;

import by.aliyeva.ecommerce.dto.CardInfoCreateUpdateDto;
import by.aliyeva.ecommerce.dto.CardInfoReadDto;
import by.aliyeva.ecommerce.entity.CardInfo;
import by.aliyeva.ecommerce.entity.User;
import by.aliyeva.ecommerce.exception.DuplicateResourceException;
import by.aliyeva.ecommerce.exception.ResourceNotFoundException;
import by.aliyeva.ecommerce.mapper.CardInfoMapper;
import by.aliyeva.ecommerce.repository.CardInfoRepository;
import by.aliyeva.ecommerce.repository.UserRepository;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CardInfoService {

  private final CardInfoRepository cardInfoRepository;
  private final UserRepository userRepository;
  private final CardInfoMapper cardInfoMapper;
  private final CacheManager cacheManager;

  @Transactional
  @CacheEvict(value = "users", key = "#cardInfoCreateUpdateDto.userId")
  public CardInfoReadDto createCard(CardInfoCreateUpdateDto cardInfoCreateUpdateDto) {
    User user = userRepository.findById(cardInfoCreateUpdateDto.getUserId())
        .orElseThrow(() -> new ResourceNotFoundException("User with id " + cardInfoCreateUpdateDto.getUserId() + " not found"));

    if (cardInfoRepository.findByNumber(cardInfoCreateUpdateDto.getNumber()).isPresent()) {
      throw new DuplicateResourceException("Card with number " + cardInfoCreateUpdateDto.getNumber() + " already exists");
    }

    CardInfo cardInfo = cardInfoMapper.toEntity(cardInfoCreateUpdateDto);
    cardInfo.setUser(user);

    CardInfo savedCard = cardInfoRepository.save(cardInfo);

    return cardInfoMapper.toDto(savedCard);
  }

  @Transactional(readOnly = true)
  public CardInfoReadDto getCardById(Long id) {
    CardInfo cardInfo = cardInfoRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Card with id " + id + " not found"));

    return cardInfoMapper.toDto(cardInfo);
  }

  @Transactional(readOnly = true)
  public List<CardInfoReadDto> getCardsByIds(List<Long> ids) {
    return cardInfoRepository.findAllById(ids).stream()
        .map(cardInfoMapper::toDto)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<CardInfoReadDto> getAllCards() {
    return cardInfoRepository.findAll().stream()
        .map(cardInfoMapper::toDto)
        .toList();
  }

  @Transactional(readOnly = true)
  public List<CardInfoReadDto> getCardsByUserId(Long userId) {
    if (!userRepository.existsById(userId)) {
      throw new ResourceNotFoundException("User with id " + userId + " not found");
    }

    return cardInfoRepository.findByUserId(userId).stream()
        .map(cardInfoMapper::toDto)
        .toList();
  }

  @Transactional
  @CacheEvict(value = "users", key = "#cardInfoCreateUpdateDto.userId")
  public CardInfoReadDto updateCard(Long id, CardInfoCreateUpdateDto cardInfoCreateUpdateDto) {
    CardInfo currentCard = cardInfoRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Card with id " + id + " not found"));

    if (!currentCard.getNumber().equals(cardInfoCreateUpdateDto.getNumber()) &&
        cardInfoRepository.findByNumber(cardInfoCreateUpdateDto.getNumber()).isPresent()) {
      throw new DuplicateResourceException("Card with number " + cardInfoCreateUpdateDto.getNumber() + " already exists");
    }

    cardInfoMapper.updateEntity(cardInfoCreateUpdateDto, currentCard);
    CardInfo updatedCard = cardInfoRepository.save(currentCard);

    return cardInfoMapper.toDto(updatedCard);
  }

  @Transactional
  public void deleteCard(Long id) {
    CardInfo cardInfo = cardInfoRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Card with id " + id + " not found"));

    Long userId = cardInfo.getUser().getId();

    cardInfoRepository.delete(cardInfo);

    Cache userCache = cacheManager.getCache("users");
    if (userCache != null) {
      userCache.evict(userId);
    }
  }
}
