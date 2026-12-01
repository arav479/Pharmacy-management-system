package com.aravind.pharmacy.inventory;

import com.aravind.pharmacy.common.exception.BusinessRuleException;
import com.aravind.pharmacy.common.exception.ResourceNotFoundException;
import com.aravind.pharmacy.medicine.Medicine;
import com.aravind.pharmacy.medicine.MedicineRepository;
import com.aravind.pharmacy.shop.Shop;
import com.aravind.pharmacy.shop.ShopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class StockTransferService {

    private final StockTransferRepository transferRepository;
    private final StockRepository stockRepository;
    private final ShopRepository shopRepository;
    private final MedicineRepository medicineRepository;

    public StockTransferService(StockTransferRepository transferRepository,
                                StockRepository stockRepository,
                                ShopRepository shopRepository,
                                MedicineRepository medicineRepository) {
        this.transferRepository = transferRepository;
        this.stockRepository = stockRepository;
        this.shopRepository = shopRepository;
        this.medicineRepository = medicineRepository;
    }

    /**
     * Transfers medicine stock from one shop branch to another.
     * Demonstrates @Transactional: all stock changes and transfer logs
     * succeed together or roll back atomically.
     */
    @Transactional
    public StockTransfer transferStock(Long medicineId, Long sourceShopId, Long destinationShopId,
                                        String batchNumber, int quantity, String notes) {

        // Step 1: Validate input
        if (sourceShopId.equals(destinationShopId)) {
            throw new BusinessRuleException("Source shop and destination shop cannot be the same");
        }
        if (quantity <= 0) {
            throw new BusinessRuleException("Transfer quantity must be greater than zero");
        }

        Shop sourceShop = shopRepository.findById(sourceShopId)
                .orElseThrow(() -> new ResourceNotFoundException("Source shop not found: " + sourceShopId));
        Shop destinationShop = shopRepository.findById(destinationShopId)
                .orElseThrow(() -> new ResourceNotFoundException("Destination shop not found: " + destinationShopId));
        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found: " + medicineId));

        // Step 2: Find source stock batch
        Stock sourceStock = stockRepository.findByShopIdAndMedicineIdAndBatchNumber(
                sourceShopId, medicineId, batchNumber.trim())
                .orElseThrow(() -> new BusinessRuleException("Stock batch '" + batchNumber + "' not found in " + sourceShop.getShopName()));

        // Step 3: CONSTRAINT: Block transfer if source shop doesn't have enough!
        if (sourceStock.getQuantity() < quantity) {
            throw new BusinessRuleException("Stock transfer blocked: source shop only has "
                    + sourceStock.getQuantity() + " units available, cannot transfer " + quantity + " units");
        }

        // Step 4: Deduct stock from source shop
        sourceStock.setQuantity(sourceStock.getQuantity() - quantity);
        stockRepository.save(sourceStock);

        // Step 5: Add stock to destination shop (update existing batch or create new record)
        Optional<Stock> destinationStockOpt = stockRepository.findByShopIdAndMedicineIdAndBatchNumber(
                destinationShopId, medicineId, batchNumber.trim());

        if (destinationStockOpt.isPresent()) {
            Stock destStock = destinationStockOpt.get();
            destStock.setQuantity(destStock.getQuantity() + quantity);
            stockRepository.save(destStock);
        } else {
            Stock newDestStock = new Stock(
                    medicine,
                    destinationShop,
                    batchNumber.trim(),
                    quantity,
                    sourceStock.getExpiryDate(),
                    sourceStock.getReorderLevel(),
                    sourceStock.getRackNumber(),
                    sourceStock.getPurchasePrice()
            );
            stockRepository.save(newDestStock);
        }

        // Step 6: Save transfer record
        StockTransfer transfer = new StockTransfer(medicine, sourceShop, destinationShop, batchNumber.trim(), quantity, notes);
        return transferRepository.save(transfer);
    }

    @Transactional(readOnly = true)
    public List<StockTransfer> getAllTransfers() {
        return transferRepository.findAllByOrderByTransferDateDesc();
    }
}
