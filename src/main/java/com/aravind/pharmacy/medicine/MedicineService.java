package com.aravind.pharmacy.medicine;

import com.aravind.pharmacy.common.exception.BusinessRuleException;
import com.aravind.pharmacy.common.exception.ResourceNotFoundException;
import com.aravind.pharmacy.medicine.dto.MedicineRequest;
import com.aravind.pharmacy.medicine.dto.MedicineResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MedicineService {

    private final MedicineRepository repository;
    private final MedicineMapper mapper;

    // Constructor injection: Spring passes in the repository and mapper.
    // (This is what @RequiredArgsConstructor was generating.)
    public MedicineService(MedicineRepository repository, MedicineMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public MedicineResponse add(MedicineRequest request) {
        if (repository.existsByNameIgnoreCaseAndManufacturerIgnoreCase(
                request.name().trim(), request.manufacturer())) {
            throw new BusinessRuleException("Medicine already exists: " + request.name());
        }
        Medicine saved = repository.save(mapper.toEntity(request));
        return mapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<MedicineResponse> search(String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessRuleException("Enter a medicine name to search");
        }
        return repository.findByNameContainingIgnoreCase(name.trim())
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MedicineResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MedicineResponse getById(Long id) {
        return mapper.toResponse(findOrThrow(id));
    }

    @Transactional
    public MedicineResponse update(Long id, MedicineRequest request) {
        Medicine medicine = findOrThrow(id);
        mapper.updateEntity(medicine, request);
        return mapper.toResponse(repository.save(medicine));
    }

    @Transactional
    public void delete(Long id) {
        Medicine medicine = findOrThrow(id);
        repository.delete(medicine);
    }

    private Medicine findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found: " + id));
    }
}