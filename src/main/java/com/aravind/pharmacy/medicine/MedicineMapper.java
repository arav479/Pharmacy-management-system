package com.aravind.pharmacy.medicine;

import com.aravind.pharmacy.medicine.dto.MedicineRequest;
import com.aravind.pharmacy.medicine.dto.MedicineResponse;
import org.springframework.stereotype.Component;

@Component
public class MedicineMapper {

    public Medicine toEntity(MedicineRequest request) {
        return new Medicine(
                request.name().trim(),
                request.category().trim(),
                request.manufacturer(),
                request.price(),
                request.prescriptionRequired());
    }

    public MedicineResponse toResponse(Medicine medicine) {
        return new MedicineResponse(
                medicine.getId(),
                medicine.getName(),
                medicine.getCategory(),
                medicine.getManufacturer(),
                medicine.getPrice(),
                medicine.getPrescriptionRequired());
    }

    // used by update: copy new values onto an existing entity
    public void updateEntity(Medicine medicine, MedicineRequest request) {
        medicine.setName(request.name().trim());
        medicine.setCategory(request.category().trim());
        medicine.setManufacturer(request.manufacturer());
        medicine.setPrice(request.price());
        medicine.setPrescriptionRequired(request.prescriptionRequired());
    }
}