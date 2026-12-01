package com.aravind.pharmacy.inventory.dto;

import jakarta.validation.constraints.NotNull;

public record StockAdjustmentRequest(
        @NotNull(message = "Quantity delta is required")
        Integer quantityDelta,

        String reason
) {
}
