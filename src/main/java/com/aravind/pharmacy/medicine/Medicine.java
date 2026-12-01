package com.aravind.pharmacy.medicine;

import jakarta.persistence.*;
import org.hibernate.type.NumericBooleanConverter;

import java.math.BigDecimal;

@Entity
@Table(name = "medicine")
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "medicine_id")
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "category", nullable = false)
    private String category;

    @Column(name = "manufacturer")
    private String manufacturer;

    @Column(name = "price", nullable = false)
    private BigDecimal price;

    @Column(name = "prescription_required", nullable = false)
    @Convert(converter = NumericBooleanConverter.class)   // NUMBER(1): 1 = true, 0 = false
    private Boolean prescriptionRequired;

    // JPA needs an empty constructor to create objects from database rows
    public Medicine() {
    }

    public Medicine(String name, String category, String manufacturer,
                    BigDecimal price, Boolean prescriptionRequired) {
        this.name = name;
        this.category = category;
        this.manufacturer = manufacturer;
        this.price = price;
        this.prescriptionRequired = prescriptionRequired;
    }

    // ---------- getters and setters ----------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Boolean getPrescriptionRequired() {
        return prescriptionRequired;
    }

    public void setPrescriptionRequired(Boolean prescriptionRequired) {
        this.prescriptionRequired = prescriptionRequired;
    }

    @Override
    public String toString() {
        return "Medicine{id=" + id + ", name='" + name + "', price=" + price + "}";
    }
}