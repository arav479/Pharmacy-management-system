package com.aravind.pharmacy.billing;

import com.aravind.pharmacy.billing.dto.SaleRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/billing")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    @PostMapping("/sales")
    public ResponseEntity<Sale> recordSale(@RequestBody SaleRequest request) {
        Sale sale = billingService.recordSale(request);
        return ResponseEntity.ok(sale);
    }

    @GetMapping("/sales")
    public List<Sale> getAllSales() {
        return billingService.getAllSales();
    }

    @GetMapping("/sales/{id}")
    public Sale getSaleById(@PathVariable Long id) {
        return billingService.getSaleById(id);
    }

    @GetMapping("/sales/shop/{shopId}")
    public List<Sale> getSalesByShop(@PathVariable Long shopId) {
        return billingService.getSalesByShop(shopId);
    }

    @GetMapping("/dashboard")
    public Map<String, Object> getSalesDashboard() {
        return billingService.getSalesDashboard();
    }
}
