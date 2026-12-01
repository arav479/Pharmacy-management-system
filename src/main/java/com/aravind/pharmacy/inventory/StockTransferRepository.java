package com.aravind.pharmacy.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockTransferRepository extends JpaRepository<StockTransfer, Long> {
    List<StockTransfer> findAllByOrderByTransferDateDesc();
    List<StockTransfer> findBySourceShopIdOrDestinationShopIdOrderByTransferDateDesc(Long sourceShopId, Long destinationShopId);
}
