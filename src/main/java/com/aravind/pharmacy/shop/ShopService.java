package com.aravind.pharmacy.shop;

import com.aravind.pharmacy.common.exception.BusinessRuleException;
import com.aravind.pharmacy.common.exception.ResourceNotFoundException;
import com.aravind.pharmacy.shop.dto.ShopRequest;
import com.aravind.pharmacy.shop.dto.ShopResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ShopService {

    private final ShopRepository repository;

    public ShopService(ShopRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ShopResponse add(ShopRequest request) {
        if (repository.existsByShopNameIgnoreCase(request.shopName().trim())) {
            throw new BusinessRuleException("Shop already exists with name: " + request.shopName());
        }
        Shop shop = new Shop(
                request.shopName().trim(),
                request.location().trim(),
                request.contactNumber() != null ? request.contactNumber().trim() : null
        );
        Shop saved = repository.save(shop);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ShopResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ShopResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public ShopResponse update(Long id, ShopRequest request) {
        Shop shop = findOrThrow(id);
        if (repository.existsByShopNameIgnoreCaseAndIdNot(request.shopName().trim(), id)) {
            throw new BusinessRuleException("Another shop already exists with name: " + request.shopName());
        }
        shop.setShopName(request.shopName().trim());
        shop.setLocation(request.location().trim());
        shop.setContactNumber(request.contactNumber() != null ? request.contactNumber().trim() : null);

        Shop saved = repository.save(shop);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Shop shop = findOrThrow(id);
        repository.delete(shop);
    }

    public Shop findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found with id: " + id));
    }

    private ShopResponse toResponse(Shop shop) {
        return new ShopResponse(
                shop.getId(),
                shop.getShopName(),
                shop.getLocation(),
                shop.getContactNumber()
        );
    }
}
