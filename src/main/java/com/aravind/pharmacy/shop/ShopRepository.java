package com.aravind.pharmacy.shop;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ShopRepository extends JpaRepository<Shop, Long> {

    boolean existsByShopNameIgnoreCase(String shopName);

    boolean existsByShopNameIgnoreCaseAndIdNot(String shopName, Long id);

    Optional<Shop> findByShopNameIgnoreCase(String shopName);
}
