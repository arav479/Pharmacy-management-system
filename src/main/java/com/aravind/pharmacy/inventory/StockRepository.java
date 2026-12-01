package com.aravind.pharmacy.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StockRepository extends JpaRepository<Stock, Long> {

    List<Stock> findByShopId(Long shopId);

    List<Stock> findByMedicineId(Long medicineId);

    List<Stock> findByShopIdAndMedicineId(Long shopId, Long medicineId);

    Optional<Stock> findByShopIdAndMedicineIdAndBatchNumber(Long shopId, Long medicineId, String batchNumber);

    boolean existsByShopIdAndMedicineIdAndBatchNumber(Long shopId, Long medicineId, String batchNumber);

    @Query("SELECT s FROM Stock s JOIN FETCH s.medicine JOIN FETCH s.shop WHERE s.quantity <= s.reorderLevel AND (:shopId IS NULL OR s.shop.id = :shopId)")
    List<Stock> findLowStock(@Param("shopId") Long shopId);

    @Query("SELECT s FROM Stock s JOIN FETCH s.medicine JOIN FETCH s.shop WHERE s.expiryDate <= :expiryDate AND (:shopId IS NULL OR s.shop.id = :shopId)")
    List<Stock> findExpiringBefore(@Param("expiryDate") LocalDate expiryDate, @Param("shopId") Long shopId);

    @Query("SELECT DISTINCT s.rackNumber FROM Stock s WHERE s.shop.id = :shopId AND s.medicine.id = :medicineId AND s.rackNumber IS NOT NULL")
    List<String> findRackNumbers(@Param("shopId") Long shopId, @Param("medicineId") Long medicineId);

    @Query("SELECT COALESCE(SUM(s.quantity), 0) FROM Stock s WHERE s.medicine.id = :medicineId AND s.expiryDate > CURRENT_DATE")
    Long getAvailableQuantity(@Param("medicineId") Long medicineId);

    @Query("SELECT s FROM Stock s JOIN FETCH s.medicine JOIN FETCH s.shop")
    List<Stock> findAllWithDetails();
}
