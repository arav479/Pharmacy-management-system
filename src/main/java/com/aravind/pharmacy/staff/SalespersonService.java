package com.aravind.pharmacy.staff;

import com.aravind.pharmacy.common.exception.ResourceNotFoundException;
import com.aravind.pharmacy.shop.Shop;
import com.aravind.pharmacy.shop.ShopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SalespersonService {

    private final SalespersonRepository salespersonRepository;
    private final ShopRepository shopRepository;

    public SalespersonService(SalespersonRepository salespersonRepository, ShopRepository shopRepository) {
        this.salespersonRepository = salespersonRepository;
        this.shopRepository = shopRepository;
    }

    @Transactional(readOnly = true)
    public List<Salesperson> getAllSalespersons() {
        return salespersonRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Salesperson getById(Long id) {
        return salespersonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Salesperson not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Salesperson> getByShopId(Long shopId) {
        return salespersonRepository.findByShopId(shopId);
    }

    @Transactional
    public Salesperson createSalesperson(String name, Long shopId, String permissions, String phone) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found with id: " + shopId));

        Salesperson salesperson = new Salesperson(name, shop, permissions, phone);
        return salespersonRepository.save(salesperson);
    }
}
