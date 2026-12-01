package com.aravind.pharmacy.billing;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {

    List<Sale> findAllByOrderBySaleDateDesc();

    List<Sale> findByShopIdOrderBySaleDateDesc(Long shopId);

    List<Sale> findBySaleDateBetweenOrderBySaleDateAsc(LocalDateTime start, LocalDateTime end);

    @Query("SELECT s FROM Sale s LEFT JOIN FETCH s.items i LEFT JOIN FETCH i.stock st LEFT JOIN FETCH st.medicine")
    List<Sale> findAllWithItemsAndMedicines();
}
