package com.aravind.pharmacy.medicine.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record MedicineRequest(
        @NotBlank String name,
        @NotBlank String category,
        String manufacturer,
        @NotNull @PositiveOrZero BigDecimal price,
        boolean prescriptionRequired) {
}