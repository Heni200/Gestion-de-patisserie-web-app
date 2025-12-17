package com.DK_Soft.Stock_management.repository;

import com.DK_Soft.Stock_management.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    @Query("SELECT c FROM Customer c WHERE " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.city) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Customer> findByKeyword(String keyword, Pageable pageable);
    
    @Query("SELECT c, SUM(s.totalAmount) as totalUnpaid FROM Customer c " +
           "JOIN c.sales s WHERE s.paid = false " +
           "GROUP BY c ORDER BY totalUnpaid DESC")
    List<Object[]> findCustomersWithUnpaidAmounts();
    
    @Query("SELECT c, SUM(s.totalAmount) as totalAmount FROM Customer c " +
           "JOIN c.sales s WHERE MONTH(s.createdDate) = :month AND YEAR(s.createdDate) = :year " +
           "GROUP BY c ORDER BY totalAmount DESC")
    List<Object[]> findTopCustomersByMonth(int month, int year);
}
