package com.DK_Soft.Stock_management.controller;

import com.DK_Soft.Stock_management.dto.CustomerDto;
import com.DK_Soft.Stock_management.dto.CustomerPaymentDto;
import com.DK_Soft.Stock_management.dto.SupplierDto;
import com.DK_Soft.Stock_management.dto.SupplierPaymentDto;
import com.DK_Soft.Stock_management.service.CustomerPaymentService;
import com.DK_Soft.Stock_management.service.CustomerService;
import com.DK_Soft.Stock_management.service.SupplierPaymentService;
import com.DK_Soft.Stock_management.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PaymentController {

    private final CustomerService customerService;
    private final SupplierService supplierService;
    private final CustomerPaymentService customerPaymentService;
    private final SupplierPaymentService supplierPaymentService;

    // Customer Balances
    @GetMapping("/customers/balances")
    public ResponseEntity<Page<CustomerDto>> getCustomerBalances(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name"));
        Page<CustomerDto> customers = search != null && !search.isEmpty()
                ? customerService.searchCustomers(search, pageable)
                : customerService.findAll(pageable);
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/customers/balances/total")
    public ResponseEntity<Double> getTotalCustomerBalance() {
        Double total = customerService.getTotalBalance();
        return ResponseEntity.ok(total);
    }

    // Supplier Balances
    @GetMapping("/suppliers/balances")
    public ResponseEntity<Page<SupplierDto>> getSupplierBalances(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name"));
        Page<SupplierDto> suppliers = search != null && !search.isEmpty()
                ? supplierService.searchSuppliers(search, pageable)
                : supplierService.findAll(pageable);
        return ResponseEntity.ok(suppliers);
    }

    @GetMapping("/suppliers/balances/total")
    public ResponseEntity<Double> getTotalSupplierBalance() {
        Double total = supplierService.getTotalBalance();
        return ResponseEntity.ok(total);
    }

    // Customer Payments
    @PostMapping("/customers")
    public ResponseEntity<CustomerPaymentDto> createCustomerPayment(@RequestBody CustomerPaymentDto dto) {
        return ResponseEntity.ok(customerPaymentService.createPayment(dto));
    }

    @GetMapping("/customers")
    public ResponseEntity<Page<CustomerPaymentDto>> getCustomerPayments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer customerId,
            @RequestParam(required = false) String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "paymentDate"));
        Page<CustomerPaymentDto> payments;

        if (search != null && !search.isEmpty()) {
            payments = customerPaymentService.searchPayments(search, pageable);
        } else if (customerId != null) {
            payments = customerPaymentService.getPaymentsByCustomer(customerId, pageable);
        } else {
            payments = customerPaymentService.getAllPayments(pageable);
        }

        return ResponseEntity.ok(payments);
    }

    // Supplier Payments
    @PostMapping("/suppliers")
    public ResponseEntity<SupplierPaymentDto> createSupplierPayment(@RequestBody SupplierPaymentDto dto) {
        return ResponseEntity.ok(supplierPaymentService.createPayment(dto));
    }

    @GetMapping("/suppliers")
    public ResponseEntity<Page<SupplierPaymentDto>> getSupplierPayments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer supplierId,
            @RequestParam(required = false) String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "paymentDate"));
        Page<SupplierPaymentDto> payments;

        if (search != null && !search.isEmpty()) {
            payments = supplierPaymentService.searchPayments(search, pageable);
        } else if (supplierId != null) {
            payments = supplierPaymentService.getPaymentsBySupplier(supplierId, pageable);
        } else {
            payments = supplierPaymentService.getAllPayments(pageable);
        }

        return ResponseEntity.ok(payments);
    }
}

