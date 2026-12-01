package com.aravind.pharmacy.prescription;

import com.aravind.pharmacy.common.exception.ResourceNotFoundException;
import com.aravind.pharmacy.customer.Customer;
import com.aravind.pharmacy.customer.CustomerRepository;
import com.aravind.pharmacy.staff.Salesperson;
import com.aravind.pharmacy.staff.SalespersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final CustomerRepository customerRepository;
    private final SalespersonRepository salespersonRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository,
                               CustomerRepository customerRepository,
                               SalespersonRepository salespersonRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.customerRepository = customerRepository;
        this.salespersonRepository = salespersonRepository;
    }

    @Transactional(readOnly = true)
    public List<Prescription> getAllPrescriptions(RxStatus status) {
        if (status != null) {
            return prescriptionRepository.findByStatus(status);
        }
        return prescriptionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Prescription> getPendingPrescriptions() {
        return prescriptionRepository.findByStatus(RxStatus.PENDING);
    }

    @Transactional(readOnly = true)
    public List<Prescription> getByCustomerId(Long customerId) {
        return prescriptionRepository.findByCustomerId(customerId);
    }

    @Transactional(readOnly = true)
    public Prescription getById(Long id) {
        return prescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription not found with id: " + id));
    }

    @Transactional
    public Prescription uploadPrescription(Long customerId, String documentPath, String notes) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));

        if (documentPath == null || documentPath.isBlank()) {
            documentPath = "rx_prescription_" + System.currentTimeMillis() + ".pdf";
        }

        Prescription prescription = new Prescription(customer, documentPath, notes);
        return prescriptionRepository.save(prescription);
    }

    @Transactional
    public Prescription approvePrescription(Long prescriptionId, Long salespersonId) {
        Prescription prescription = getById(prescriptionId);

        Salesperson salesperson = null;
        if (salespersonId != null) {
            salesperson = salespersonRepository.findById(salespersonId).orElse(null);
        }

        prescription.setStatus(RxStatus.APPROVED);
        prescription.setVerifiedBy(salesperson);
        prescription.setVerifiedAt(LocalDateTime.now());

        return prescriptionRepository.save(prescription);
    }

    @Transactional
    public Prescription rejectPrescription(Long prescriptionId, Long salespersonId, String reason) {
        Prescription prescription = getById(prescriptionId);

        Salesperson salesperson = null;
        if (salespersonId != null) {
            salesperson = salespersonRepository.findById(salespersonId).orElse(null);
        }

        prescription.setStatus(RxStatus.REJECTED);
        prescription.setVerifiedBy(salesperson);
        prescription.setVerifiedAt(LocalDateTime.now());
        if (reason != null && !reason.isBlank()) {
            prescription.setNotes((prescription.getNotes() != null ? prescription.getNotes() + " | " : "") + "Reason: " + reason);
        }

        return prescriptionRepository.save(prescription);
    }
}
