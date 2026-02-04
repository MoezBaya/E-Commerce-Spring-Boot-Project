package com.example.ecom.mapper;

import com.example.ecom.model.Address;
import com.example.ecom.payload.AdresseDTO;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AddressMapper {

    AdresseDTO toDto(Address address);

    Address toEntity(AdresseDTO dto);

    @Mapping(target = "addressId", ignore = true)
    @Mapping(target = "user", ignore = true)
    void updateEntityFromDto(AdresseDTO dto, @MappingTarget Address address);

    List<AdresseDTO> toDtoList(List<Address> addresses);
}
