package com.aravind.pharmacy.inventory;

import com.aravind.pharmacy.medicine.Medicine;
import com.aravind.pharmacy.shop.Shop;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Tracks every inter-branch stock movement with full audit metadata.
 * 'status' column (PENDING / IN_TRANSIT / COMPLETED / CANCELLED) ensures
 * data consistency when a transfer is initiated vs. physically completed.
 */
@Entity
@Table(name = "stock_transfer")
public class StockTransfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transfer_id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "medicine_id", nullable = false)
    private Medicine medicine;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "source_shop_id", nullable = false)
    private Shop sourceShop;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "destination_shop_id", nullable = false)
    private Shop destinationShop;

    @Column(name = "batch_number", nullable = false, length = 50)
    private String batchNumber;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "transfer_date", nullable = false)
    private LocalDateTime transferDate;

    @Column(name = "notes")
    private String notes;

    /**
     * Transfer lifecycle status. Hibernate ddl-auto=update will ADD this
     * column to the existing stock_transfer table automatically on next boot.
     * Allowed values: PENDING, IN_TRANSIT, COMPLETED, CANCELLED
     */
    @Column(name = "transfer_status", nullable = false, length = 20)
    private String status = "COMPLETED";

    public StockTransfer() {
    }

    public StockTransfer(Medicine medicine, Shop sourceShop, Shop destinationShop,
                         String batchNumber, Integer quantity, String notes) {
        this.medicine = medicine;
        this.sourceShop = sourceShop;
        this.destinationShop = destinationShop;
        this.batchNumber = batchNumber;
        this.quantity = quantity;
        this.notes = notes;
        this.transferDate = LocalDateTime.now();
        this.status = "COMPLETED";
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public void setMedicine(Medicine medicine) {
        this.medicine = medicine;
    }

    public Shop getSourceShop() {
        return sourceShop;
    }

    public void setSourceShop(Shop sourceShop) {
        this.sourceShop = sourceShop;
    }

    public Shop getDestinationShop() {
        return destinationShop;
    }

    public void setDestinationShop(Shop destinationShop) {
        this.destinationShop = destinationShop;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public LocalDateTime getTransferDate() {
        return transferDate;
    }

    public void setTransferDate(LocalDateTime transferDate) {
        this.transferDate = transferDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
