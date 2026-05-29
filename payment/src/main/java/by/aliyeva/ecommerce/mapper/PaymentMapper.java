package by.aliyeva.ecommerce.mapper;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

import by.aliyeva.ecommerce.model.dto.PaymentDto;
import by.aliyeva.ecommerce.model.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = SPRING)
public interface PaymentMapper {

  PaymentDto toDto(Payment payment);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "status", ignore = true)
  @Mapping(target = "timestamp", ignore = true)
  Payment toEntity(PaymentDto paymentDto);
}

