package by.aliyeva.ecommerce.mapper;

import by.aliyeva.ecommerce.dto.UserCreateUpdateDto;
import by.aliyeva.ecommerce.dto.UserReadDto;
import by.aliyeva.ecommerce.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = CardInfoMapper.class)
public interface UserMapper {

  @Mapping(target = "cards", source = "cards")
  UserReadDto toDto(User user);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "cards", ignore = true)
  User toEntity(UserCreateUpdateDto dto);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "cards", ignore = true)
  void updateEntity(UserCreateUpdateDto dto, @MappingTarget User user);
}

