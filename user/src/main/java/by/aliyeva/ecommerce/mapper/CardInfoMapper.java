package by.aliyeva.ecommerce.mapper;

import by.aliyeva.ecommerce.dto.CardInfoCreateUpdateDto;
import by.aliyeva.ecommerce.dto.CardInfoReadDto;
import by.aliyeva.ecommerce.entity.CardInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CardInfoMapper {

  @Mapping(source = "user.id", target = "userId")
  CardInfoReadDto toDto(CardInfo cardInfo);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "user", ignore = true)
  CardInfo toEntity(CardInfoCreateUpdateDto dto);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "user", ignore = true)
  void updateEntity(CardInfoCreateUpdateDto dto, @MappingTarget CardInfo cardInfo);
}