package com.example.ecom.controller;

import com.example.ecom.model.User;
import com.example.ecom.payload.AdresseDTO;
import com.example.ecom.service.AddressService;
import com.example.ecom.util.AuthUtil;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AddressController {

    @Autowired
    AuthUtil authUtil;

    @Autowired
    AddressService addressService;

    @PostMapping("/addresses")
    public ResponseEntity<AdresseDTO>createAddress(@Valid @RequestBody AdresseDTO adresseDTO) {
        User user = authUtil.loggedInUser();
        AdresseDTO savedAddressDTO = addressService.createAddress(adresseDTO, user);
        return new ResponseEntity<>(savedAddressDTO, HttpStatus.CREATED);
    }

    @GetMapping("/addresses")
    public ResponseEntity<List<AdresseDTO>>getAllAddresses() {
        List<AdresseDTO> getAllAddressDTO = addressService.getAllAddresses();
        return new ResponseEntity<>(getAllAddressDTO, HttpStatus.OK);
    }

    @GetMapping("/addresses/{addressId}")
    public ResponseEntity<AdresseDTO> getAddressById(@PathVariable Long addressId) {
        AdresseDTO addressDTO = addressService.getAddressById(addressId);
        return new ResponseEntity<>(addressDTO, HttpStatus.OK);
    }

    @GetMapping("/users/addresses")
    public ResponseEntity<List<AdresseDTO>> getUserAddresses() {
        User user = authUtil.loggedInUser();
        List<AdresseDTO> addressDTO = addressService.getUserAddresses(user);
        return new ResponseEntity<>(addressDTO, HttpStatus.OK);
    }

    @PutMapping("/addresses/{addressId}")
    public ResponseEntity<AdresseDTO> updateAddressById(@PathVariable Long addressId,
                                                        @RequestBody AdresseDTO adresseDTO) {
        AdresseDTO updatedAddressDTO = addressService.updateAddressById(addressId, adresseDTO);
        return new ResponseEntity<>(updatedAddressDTO, HttpStatus.OK);
    }

    @DeleteMapping("/addresses/{addressId}")
    public ResponseEntity<Void> deleteAddress(@PathVariable Long addressId) {
        addressService.deleteAddress(addressId);
        return ResponseEntity.noContent().build();
    }
}
