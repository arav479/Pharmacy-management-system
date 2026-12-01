package com.aravind.pharmacy.inventory;

import com.aravind.pharmacy.common.exception.BusinessRuleException;
import com.aravind.pharmacy.common.exception.ResourceNotFoundException;
import com.aravind.pharmacy.inventory.dto.*;
import com.aravind.pharmacy.medicine.Medicine;
import com.aravind.pharmacy.medicine.MedicineRepository;
import com.aravind.pharmacy.shop.Shop;
import com.aravind.pharmacy.shop.ShopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StockService {

    private final StockRepository stockRepository;
    private final MedicineRepository medicineRepository;
    private final ShopRepository shopRepository;

    public StockService(StockRepository stockRepository,
                        MedicineRepository medicineRepository,
                        ShopRepository shopRepository) {
        this.stockRepository = stockRepository;
        this.medicineRepository = medicineRepository;
        this.shopRepository = shopRepository;
    }

    @Transactional
    public StockResponse addStock(StockRequest request) {
        Medicine medicine = medicineRepository.findById(request.medicineId())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found: " + request.medicineId()));
        Shop shop = shopRepository.findById(request.shopId())
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found: " + request.shopId()));

        if (stockRepository.existsByShopIdAndMedicineIdAndBatchNumber(
                request.shopId(), request.medicineId(), request.batchNumber().trim())) {
            throw new BusinessRuleException("Stock batch " + request.batchNumber() + " already exists for medicine "
                    + medicine.getName() + " in shop " + shop.getShopName());
        }

        Stock stock = new Stock(
                medicine,
                shop,
                request.batchNumber().trim(),
                request.quantity(),
                request.expiryDate(),
                request.reorderLevel(),
                request.rackNumber() != null ? request.rackNumber().trim() : null,
                request.purchasePrice()
        );

        Stock saved = stockRepository.save(stock);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<StockResponse> getStocks(Long shopId, Long medicineId) {
        List<Stock> list;
        if (shopId != null && medicineId != null) {
            list = stockRepository.findByShopIdAndMedicineId(shopId, medicineId);
        } else if (shopId != null) {
            list = stockRepository.findByShopId(shopId);
        } else if (medicineId != null) {
            list = stockRepository.findByMedicineId(medicineId);
        } else {
            list = stockRepository.findAllWithDetails();
        }

        return list.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public StockResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public StockResponse update(Long id, StockRequest request) {
        Stock stock = findOrThrow(id);

        Medicine medicine = medicineRepository.findById(request.medicineId())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found: " + request.medicineId()));
        Shop shop = shopRepository.findById(request.shopId())
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found: " + request.shopId()));

        stock.setMedicine(medicine);
        stock.setShop(shop);
        stock.setBatchNumber(request.batchNumber().trim());
        stock.setQuantity(request.quantity());
        stock.setExpiryDate(request.expiryDate());
        stock.setReorderLevel(request.reorderLevel());
        stock.setRackNumber(request.rackNumber() != null ? request.rackNumber().trim() : null);
        stock.setPurchasePrice(request.purchasePrice());

        Stock updated = stockRepository.save(stock);
        return toResponse(updated);
    }

    @Transactional
    public StockResponse adjustStock(Long id, StockAdjustmentRequest request) {
        Stock stock = findOrThrow(id);
        int newQuantity = stock.getQuantity() + request.quantityDelta();
        if (newQuantity < 0) {
            throw new BusinessRuleException("Cannot adjust stock below zero. Current quantity: "
                    + stock.getQuantity() + ", requested delta: " + request.quantityDelta());
        }
        stock.setQuantity(newQuantity);
        Stock updated = stockRepository.save(stock);
        return toResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        Stock stock = findOrThrow(id);
        stockRepository.delete(stock);
    }

    @Transactional(readOnly = true)
    public List<StockResponse> getLowStockAlerts(Long shopId) {
        return stockRepository.findLowStock(shopId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StockResponse> getExpiringAlerts(Long shopId, int daysAhead) {
        LocalDate thresholdDate = LocalDate.now().plusDays(daysAhead);
        return stockRepository.findExpiringBefore(thresholdDate, shopId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> getRackNumbers(Long shopId, Long medicineId) {
        return stockRepository.findRackNumbers(shopId, medicineId);
    }

    @Transactional(readOnly = true)
    public StockAvailabilityResponse checkAvailability(Long medicineId) {
        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found: " + medicineId));

        List<Stock> stocks = stockRepository.findByMedicineId(medicineId);
        LocalDate today = LocalDate.now();

        Map<Shop, List<Stock>> byShop = stocks.stream()
                .filter(s -> s.getExpiryDate().isAfter(today))
                .collect(Collectors.groupingBy(Stock::getShop));

        long totalAvailable = 0;
        List<StockAvailabilityResponse.ShopStockInfo> shopInfos = new ArrayList<>();

        for (Map.Entry<Shop, List<Stock>> entry : byShop.entrySet()) {
            Shop shop = entry.getKey();
            long shopQty = entry.getValue().stream().mapToLong(Stock::getQuantity).sum();
            totalAvailable += shopQty;

            String rack = entry.getValue().stream()
                    .map(Stock::getRackNumber)
                    .filter(r -> r != null && !r.isBlank())
                    .findFirst()
                    .orElse(null);

            shopInfos.add(new StockAvailabilityResponse.ShopStockInfo(
                    shop.getId(),
                    shop.getShopName(),
                    shopQty,
                    rack
            ));
        }

        return new StockAvailabilityResponse(medicine.getId(), medicine.getName(), totalAvailable, shopInfos);
    }

    public Stock findOrThrow(Long id) {
        return stockRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stock record not found with id: " + id));
    }

    private StockResponse toResponse(Stock s) {
        LocalDate today = LocalDate.now();
        boolean isLowStock = s.getQuantity() != null && s.getReorderLevel() != null && s.getQuantity() <= s.getReorderLevel();
        boolean isExpired = s.getExpiryDate() != null && s.getExpiryDate().isBefore(today);

        return new StockResponse(
                s.getId(),
                s.getMedicine() != null ? s.getMedicine().getId() : null,
                s.getMedicine() != null ? s.getMedicine().getName() : null,
                s.getShop() != null ? s.getShop().getId() : null,
                s.getShop() != null ? s.getShop().getShopName() : null,
                s.getBatchNumber(),
                s.getQuantity(),
                s.getExpiryDate(),
                s.getReorderLevel(),
                s.getRackNumber(),
                s.getPurchasePrice(),
                isLowStock,
                isExpired
        );
    }
}
