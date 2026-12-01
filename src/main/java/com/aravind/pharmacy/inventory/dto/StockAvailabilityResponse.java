package com.aravind.pharmacy.inventory.dto;

import java.util.List;

public record StockAvailabilityResponse(
        Long medicineId,
        String medicineName,
        Long totalAvailableQuantity,
        List<ShopStockInfo> shopStocks
) {
    public record ShopStockInfo(
            Long shopId,
            String shopName,
            Long availableQuantity,
            String rackNumber
    ) {
    }
}
