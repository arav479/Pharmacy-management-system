package com.aravind.pharmacy.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StockRequest(
        @NotNull(message = "Medicine ID is required")
        Long medicineId,

        @NotNull(message = "Shop ID is required")
        Long shopId,

        @NotBlank(message = "Batch number cannot be blank")
        String batchNumber,

        @NotNull(message = "Quantity is required")
        @PositiveOrZero(message = "Quantity must be zero or positive")
        Integer quantity,

        @NotNull(message = "Expiry date is required")
        LocalDate expiryDate,

        @NotNull(message = "Reorder level is required")
        @PositiveOrZero(message = "Reorder level must be zero or positive")
        Integer reorderLevel,

        String rackNumber,

        @NotNull(message = "Purchase price is required")
        @PositiveOrZero(message = "Purchase price must be zero or positive")
        BigDecimal purchasePrice
) {
}
