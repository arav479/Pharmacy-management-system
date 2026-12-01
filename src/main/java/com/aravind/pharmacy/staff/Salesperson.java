package com.aravind.pharmacy.staff;

import com.aravind.pharmacy.shop.Shop;
import jakarta.persistence.*;

@Entity
@Table(name = "salesperson")
public class Salesperson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "salesperson_id")
    private Long id;

    @Column(name = "user_id")
    private Long userId = 2L; // Default user_id for staff in sample data

    @Column(name = "name", nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;

    @Column(name = "permissions")
    private String permissions;

    @Column(name = "phone")
    private String phone;

    public Salesperson() {
    }

    public Salesperson(String name, Shop shop, String permissions, String phone) {
        this.name = name;
        this.shop = shop;
        this.permissions = permissions;
        this.phone = phone;
        this.userId = 2L;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Shop getShop() {
        return shop;
    }

    public void setShop(Shop shop) {
        this.shop = shop;
    }

    public String getPermissions() {
        return permissions;
    }

    public void setPermissions(String permissions) {
        this.permissions = permissions;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
