package com.aravind.pharmacy.medicine.dto;

import java.math.BigDecimal;

public record MedicineResponse(
        Long id,
        String name,
        String category,
        String manufacturer,
        BigDecimal price,
        boolean prescriptionRequired) {
}