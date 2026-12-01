package com.aravind.pharmacy.medicine;

import com.aravind.pharmacy.medicine.dto.MedicineRequest;
import com.aravind.pharmacy.medicine.dto.MedicineResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {

    private final MedicineService service;

    public MedicineController(MedicineService service) {
        this.service = service;
    }

    @PostMapping                                   // POST   /api/medicines
    public ResponseEntity<MedicineResponse> add(@Valid @RequestBody MedicineRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.add(request));
    }

    @GetMapping                                    // GET    /api/medicines
    public List<MedicineResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/search")                         // GET    /api/medicines/search?name=dolo
    public List<MedicineResponse> search(@RequestParam String name) {
        return service.search(name);
    }

    @GetMapping("/{id}")                           // GET    /api/medicines/5
    public MedicineResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")                           // PUT    /api/medicines/5
    public MedicineResponse update(@PathVariable Long id,
                                   @Valid @RequestBody MedicineRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")                        // DELETE /api/medicines/5
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}