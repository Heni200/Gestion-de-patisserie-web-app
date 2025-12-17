package com.DK_Soft.Stock_management.controller;

import com.DK_Soft.Stock_management.dto.CustomerDto;
import com.DK_Soft.Stock_management.dto.PageResponse;
import com.DK_Soft.Stock_management.dto.TopCustomerDto;
import com.DK_Soft.Stock_management.service.CustomerService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("customers")
@RequiredArgsConstructor
@Tag(name = "Customer")
@PreAuthorize("hasRole('ADMIN')")
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<CustomerDto> saveCustomer(
            @Valid @RequestBody CustomerDto customerDto
    ) {
        return ResponseEntity.ok(customerService.save(customerDto));
    }

    @GetMapping("/{customer-id}")
    public ResponseEntity<CustomerDto> findCustomerById(
            @PathVariable("customer-id") Integer customerId
    ) {
        return ResponseEntity.ok(customerService.findById(customerId));
    }

    @GetMapping
    public ResponseEntity<PageResponse<CustomerDto>> findAllCustomers(
            @RequestParam(name = "page", defaultValue = "0", required = false) int page,
            @RequestParam(name = "size", defaultValue = "10", required = false) int size,
            @RequestParam(name = "keyword", required = false) String keyword
    ) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return ResponseEntity.ok(customerService.findCustomersByKeyword(keyword, page, size));
        }
        return ResponseEntity.ok(customerService.findAllCustomers(page, size));
    }

    @GetMapping("/all")
    public ResponseEntity<List<CustomerDto>> findAllCustomersWithoutPagination() {
        return ResponseEntity.ok(customerService.findAll());
    }

    @GetMapping("/unpaid-amounts")
    public ResponseEntity<List<TopCustomerDto>> getCustomersWithUnpaidAmounts() {
        return ResponseEntity.ok(customerService.getCustomersWithUnpaidAmounts());
    }

    @GetMapping("/top-by-month")
    public ResponseEntity<List<TopCustomerDto>> getTopCustomersByMonth(
            @RequestParam(name = "month") int month,
            @RequestParam(name = "year") int year
    ) {
        return ResponseEntity.ok(customerService.getTopCustomersByMonth(month, year));
    }

    @PutMapping("/{customer-id}")
    public ResponseEntity<CustomerDto> updateCustomer(
            @PathVariable("customer-id") Integer customerId,
            @Valid @RequestBody CustomerDto customerDto
    ) {
        customerDto.setId(customerId);
        return ResponseEntity.ok(customerService.update(customerDto));
    }

    @DeleteMapping("/{customer-id}")
    public ResponseEntity<Void> deleteCustomer(
            @PathVariable("customer-id") Integer customerId
    ) {
        customerService.delete(customerId);
        return ResponseEntity.noContent().build();
    }
}
