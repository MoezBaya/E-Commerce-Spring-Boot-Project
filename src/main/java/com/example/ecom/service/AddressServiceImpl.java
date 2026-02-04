package com.example.ecom.service;
import com.example.ecom.exceptions.ResourceNotFoundException;
import com.example.ecom.mapper.AddressMapper;
import com.example.ecom.model.Address;
import com.example.ecom.model.User;
import com.example.ecom.payload.AdresseDTO;
import com.example.ecom.repositories.AddressRepository;
import com.example.ecom.repositories.UserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private static final Logger log = LoggerFactory.getLogger(AddressServiceImpl.class);

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final AddressMapper addressMapper;

    @Override
    public AdresseDTO createAddress(@Valid AdresseDTO dto, User authenticatedUser) {
        sanitizeAddressDTO(dto);

        Address address = addressMapper.toEntity(dto);
        authenticatedUser.addAddress(address); // bidirectionnel

        Address saved = addressRepository.save(address);
        log.info("Address created for user ID: {}", authenticatedUser.getUserId());

        return addressMapper.toDto(saved);
    }

    @Override
    public List<AdresseDTO> getAllAddresses() {
        return addressMapper.toDtoList(addressRepository.findAll());
    }

    @Override
    public AdresseDTO getAddressById(Long addressId) {
        Address address = addressRepository.findById(addressId).orElseThrow(
                () -> new ResourceNotFoundException("Address", "id", addressId)
        );
        return addressMapper.toDto(address);
    }

    @Override
    public List<AdresseDTO> getUserAddresses(User authenticatedUser) {
        return addressMapper.toDtoList(authenticatedUser.getAddresses());
    }

    @Override
    public AdresseDTO updateAddressById(Long addressId, @Valid AdresseDTO dto) {
        Address address = addressRepository.findById(addressId).orElseThrow(
                () -> new ResourceNotFoundException("Address", "id", addressId)
        );

        sanitizeAddressDTO(dto);

        // Mise à jour partielle - ignore les valeurs nulles
        addressMapper.updateEntityFromDto(dto, address);

        Address updated = addressRepository.save(address);

        log.info("Address updated - ID: {}", addressId);
        return addressMapper.toDto(updated);
    }

    @Override
    public void deleteAddress(Long addressId) {
        Address address = addressRepository.findById(addressId).orElseThrow(
                () -> new ResourceNotFoundException("Address", "id", addressId)
        );

        User user = address.getUser();
        user.removeAddress(address); // Utilise une méthode utilitaire pour maintenir l'état bidirectionnel
        userRepository.save(user);   // Déclenche la suppression via orphanRemoval=true

        log.warn("Address deleted - ID: {}", addressId);
    }

    // ===================== MÉTHODES UTILITAIRES =====================

    private void sanitizeAddressDTO(AdresseDTO dto) {
        if (dto.getStreet() != null) dto.setStreet(Jsoup.clean(dto.getStreet(), Safelist.basic()));
        if (dto.getBuildingName() != null) dto.setBuildingName(Jsoup.clean(dto.getBuildingName(), Safelist.basic()));
        if (dto.getCity() != null) dto.setCity(Jsoup.clean(dto.getCity(), Safelist.basic()));
        if (dto.getState() != null) dto.setState(Jsoup.clean(dto.getState(), Safelist.basic()));
        if (dto.getCountry() != null) dto.setCountry(Jsoup.clean(dto.getCountry(), Safelist.basic()));
        if (dto.getPincode() != null) dto.setPincode(Jsoup.clean(dto.getPincode(), Safelist.none())); // code postal
    }
}