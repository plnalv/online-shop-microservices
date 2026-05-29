package by.aliyeva.ecommerce.mapper;

import by.aliyeva.ecommerce.model.dto.OrderDto;
import by.aliyeva.ecommerce.model.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;

@Mapper(componentModel = ComponentModel.SPRING, uses = OrderItemMapper.class)
public interface OrderMapper {

  @Mapping(target = "userEmail", ignore = true)
  OrderDto toDto(Order order);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "userId", ignore = true)
  @Mapping(target = "status", ignore = true)
  @Mapping(target = "creationDate", ignore = true)
  Order toEntity(OrderDto orderDto);
}
