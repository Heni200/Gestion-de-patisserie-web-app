package com.DK_Soft.Stock_management.repository;

import com.DK_Soft.Stock_management.entity.CustomerPayment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerPaymentRepository extends JpaRepository<CustomerPayment, Integer> {
    Page<CustomerPayment> findByCustomerId(Integer customerId, Pageable pageable);

    @Query("SELECT cp FROM CustomerPayment cp WHERE " +
           "LOWER(cp.customer.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(cp.notes) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<CustomerPayment> searchPayments(@Param("search") String search, Pageable pageable);
}

