package com.aravind.pharmacy.inventory;

import com.aravind.pharmacy.inventory.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final StockService service;
    private final StockTransferService transferService;

    public InventoryController(StockService service, StockTransferService transferService) {
        this.service = service;
        this.transferService = transferService;
    }

    @PostMapping("/stocks")
    public ResponseEntity<StockResponse> addStock(@Valid @RequestBody StockRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addStock(request));
    }

    @GetMapping("/stocks")
    public List<StockResponse> getStocks(
            @RequestParam(required = false) Long shopId,
            @RequestParam(required = false) Long medicineId) {
        return service.getStocks(shopId, medicineId);
    }

    @GetMapping("/stocks/{id}")
    public StockResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/stocks/{id}")
    public StockResponse update(@PathVariable Long id, @Valid @RequestBody StockRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/stocks/{id}/adjust")
    public StockResponse adjustStock(@PathVariable Long id, @Valid @RequestBody StockAdjustmentRequest request) {
        return service.adjustStock(id, request);
    }

    @DeleteMapping("/stocks/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/alerts/low-stock")
    public List<StockResponse> getLowStockAlerts(@RequestParam(required = false) Long shopId) {
        return service.getLowStockAlerts(shopId);
    }

    @GetMapping("/alerts/expiring")
    public List<StockResponse> getExpiringAlerts(
            @RequestParam(required = false) Long shopId,
            @RequestParam(defaultValue = "30") int daysAhead) {
        return service.getExpiringAlerts(shopId, daysAhead);
    }

    @GetMapping("/rack")
    public List<String> getRackNumbers(
            @RequestParam Long shopId,
            @RequestParam Long medicineId) {
        return service.getRackNumbers(shopId, medicineId);
    }

    @GetMapping("/availability/{medicineId}")
    public StockAvailabilityResponse checkAvailability(@PathVariable Long medicineId) {
        return service.checkAvailability(medicineId);
    }

    @PostMapping("/transfers")
    public ResponseEntity<StockTransfer> transferStock(@RequestBody Map<String, Object> body) {
        Long medicineId = Long.valueOf(body.get("medicineId").toString());
        Long sourceShopId = Long.valueOf(body.get("sourceShopId").toString());
        Long destinationShopId = Long.valueOf(body.get("destinationShopId").toString());
        String batchNumber = (String) body.get("batchNumber");
        int quantity = Integer.parseInt(body.get("quantity").toString());
        String notes = body.containsKey("notes") ? (String) body.get("notes") : "";

        StockTransfer transfer = transferService.transferStock(
                medicineId, sourceShopId, destinationShopId, batchNumber, quantity, notes);
        return ResponseEntity.status(HttpStatus.CREATED).body(transfer);
    }

    @GetMapping("/transfers")
    public List<StockTransfer> getAllTransfers() {
        return transferService.getAllTransfers();
    }
}
