package by.aliyeva.ecommerce.mapper;

import by.aliyeva.ecommerce.model.dto.OrderItemDto;
import by.aliyeva.ecommerce.model.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;

@Mapper(componentModel = ComponentModel.SPRING)
public interface OrderItemMapper {

  OrderItemDto toDto(OrderItem entity);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "orderId", ignore = true)
  OrderItem toEntity(OrderItemDto orderItemDto);
}
