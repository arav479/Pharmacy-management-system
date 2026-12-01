package com.aravind.pharmacy.inventory.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StockResponse(
        Long id,
        Long medicineId,
        String medicineName,
        Long shopId,
        String shopName,
        String batchNumber,
        Integer quantity,
        LocalDate expiryDate,
        Integer reorderLevel,
        String rackNumber,
        BigDecimal purchasePrice,
        boolean lowStock,
        boolean expired
) {
}
