package com.aravind.pharmacy.prescription;

import com.aravind.pharmacy.customer.Customer;
import com.aravind.pharmacy.staff.Salesperson;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "prescription")
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "prescription_id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "document_path", nullable = false, length = 500)
    private String documentPath;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RxStatus status = RxStatus.PENDING;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "verified_by")
    private Salesperson verifiedBy;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "notes")
    private String notes;

    public Prescription() {
    }

    public Prescription(Customer customer, String documentPath, String notes) {
        this.customer = customer;
        this.documentPath = documentPath;
        this.notes = notes;
        this.status = RxStatus.PENDING;
        this.uploadedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public String getDocumentPath() {
        return documentPath;
    }

    public void setDocumentPath(String documentPath) {
        this.documentPath = documentPath;
    }

    public RxStatus getStatus() {
        return status;
    }

    public void setStatus(RxStatus status) {
        this.status = status;
    }

    public Salesperson getVerifiedBy() {
        return verifiedBy;
    }

    public void setVerifiedBy(Salesperson verifiedBy) {
        this.verifiedBy = verifiedBy;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }

    public void setVerifiedAt(LocalDateTime verifiedAt) {
        this.verifiedAt = verifiedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
