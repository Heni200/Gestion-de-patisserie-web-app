package com.DK_Soft.Stock_management.repository;

import com.DK_Soft.Stock_management.entity.SupplierPayment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SupplierPaymentRepository extends JpaRepository<SupplierPayment, Integer> {
    Page<SupplierPayment> findBySupplierId(Integer supplierId, Pageable pageable);

    @Query("SELECT sp FROM SupplierPayment sp WHERE " +
           "LOWER(sp.supplier.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(sp.notes) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<SupplierPayment> searchPayments(@Param("search") String search, Pageable pageable);
}

