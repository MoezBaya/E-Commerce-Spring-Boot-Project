package com.example.ecom.service;

import java.util.List;

import com.example.ecom.model.User;
import com.example.ecom.payload.AdresseDTO;

public interface AddressService {

    AdresseDTO createAddress(AdresseDTO adresseDTO, User user);

    List<AdresseDTO> getAllAddresses();

    AdresseDTO getAddressById(Long addressId);

    List<AdresseDTO> getUserAddresses(User user);

    AdresseDTO updateAddressById(Long addressId, AdresseDTO adresseDTO);
    void deleteAddress(Long addressId);
}
