package com.aravind.pharmacy.medicine;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    List<Medicine> findByNameContainingIgnoreCase(String name);

    List<Medicine> findByCategory(String category);

    boolean existsByNameIgnoreCaseAndManufacturerIgnoreCase(String name, String manufacturer);
}