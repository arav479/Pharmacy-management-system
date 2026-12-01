package com.aravind.pharmacy.prescription;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @GetMapping
    public List<Prescription> getAll(@RequestParam(required = false) RxStatus status) {
        return prescriptionService.getAllPrescriptions(status);
    }

    @GetMapping("/pending")
    public List<Prescription> getPending() {
        return prescriptionService.getPendingPrescriptions();
    }

    @GetMapping("/customer/{customerId}")
    public List<Prescription> getByCustomer(@PathVariable Long customerId) {
        return prescriptionService.getByCustomerId(customerId);
    }

    @GetMapping("/{id}")
    public Prescription getById(@PathVariable Long id) {
        return prescriptionService.getById(id);
    }

    @PostMapping("/upload")
    public ResponseEntity<Prescription> uploadPrescription(@RequestBody Map<String, Object> body) {
        Long customerId = Long.valueOf(body.get("customerId").toString());
        String documentPath = body.containsKey("documentPath") ? (String) body.get("documentPath") : "prescription.pdf";
        String notes = body.containsKey("notes") ? (String) body.get("notes") : "";

        Prescription created = prescriptionService.uploadPrescription(customerId, documentPath, notes);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<Prescription> approvePrescription(
            @PathVariable Long id,
            @RequestParam(required = false) Long salespersonId) {
        Prescription approved = prescriptionService.approvePrescription(id, salespersonId);
        return ResponseEntity.ok(approved);
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<Prescription> rejectPrescription(
            @PathVariable Long id,
            @RequestParam(required = false) Long salespersonId,
            @RequestBody(required = false) Map<String, String> body) {
        String reason = (body != null && body.containsKey("reason")) ? body.get("reason") : "Incomplete prescription details";
        Prescription rejected = prescriptionService.rejectPrescription(id, salespersonId, reason);
        return ResponseEntity.ok(rejected);
    }
}
