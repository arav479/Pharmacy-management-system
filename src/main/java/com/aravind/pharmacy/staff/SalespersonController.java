package com.aravind.pharmacy.staff;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/staff/salespersons")
public class SalespersonController {

    private final SalespersonService salespersonService;

    public SalespersonController(SalespersonService salespersonService) {
        this.salespersonService = salespersonService;
    }

    @GetMapping
    public List<Salesperson> getAll() {
        return salespersonService.getAllSalespersons();
    }

    @GetMapping("/{id}")
    public Salesperson getById(@PathVariable Long id) {
        return salespersonService.getById(id);
    }

    @GetMapping("/shop/{shopId}")
    public List<Salesperson> getByShop(@PathVariable Long shopId) {
        return salespersonService.getByShopId(shopId);
    }

    @PostMapping
    public ResponseEntity<Salesperson> create(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        Long shopId = Long.valueOf(body.get("shopId").toString());
        String permissions = body.containsKey("permissions") ? (String) body.get("permissions") : "BILLING,INVENTORY";
        String phone = body.containsKey("phone") ? (String) body.get("phone") : "";

        Salesperson created = salespersonService.createSalesperson(name, shopId, permissions, phone);
        return ResponseEntity.ok(created);
    }
}
