package com.aravind.pharmacy.prescription;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    List<Prescription> findByStatus(RxStatus status);
    List<Prescription> findByCustomerId(Long customerId);
    List<Prescription> findByCustomerIdAndStatus(Long customerId, RxStatus status);
}
