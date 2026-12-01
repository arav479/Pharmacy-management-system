package com.aravind.pharmacy.shop.dto;

public record ShopResponse(
        Long id,
        String shopName,
        String location,
        String contactNumber
) {
}
