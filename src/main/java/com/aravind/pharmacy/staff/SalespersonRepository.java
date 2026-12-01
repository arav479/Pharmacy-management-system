package com.aravind.pharmacy.staff;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalespersonRepository extends JpaRepository<Salesperson, Long> {
    List<Salesperson> findByShopId(Long shopId);
}
