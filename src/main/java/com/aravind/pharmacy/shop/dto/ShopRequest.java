package com.aravind.pharmacy.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ShopRequest(
        @NotBlank(message = "Shop name cannot be blank")
        @Size(max = 100, message = "Shop name cannot exceed 100 characters")
        String shopName,

        @NotBlank(message = "Location cannot be blank")
        @Size(max = 200, message = "Location cannot exceed 200 characters")
        String location,

        @Size(max = 15, message = "Contact number cannot exceed 15 digits")
        String contactNumber
) {
}
