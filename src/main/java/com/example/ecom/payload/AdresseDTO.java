package com.example.ecom.payload;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdresseDTO {
    private Long addressId;
    
    @NotBlank
    @Size(min = 2)
    private String street;

    @NotBlank
    @Size(min = 2)
    @JsonProperty("buildingname")
    private String buildingName;

    @NotBlank
    @Size(min = 2)
    private String city;

    @NotBlank
    @Size(min = 2)
    private String state;

    @NotBlank
    @Size(min = 2)
    private String country;

    @NotBlank
    @Size(min = 4)
    private String pincode;
}
