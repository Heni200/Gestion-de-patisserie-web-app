package com.DK_Soft.Stock_management.service;

import com.DK_Soft.Stock_management.dto.CustomerPaymentDto;
import com.DK_Soft.Stock_management.entity.Customer;
import com.DK_Soft.Stock_management.entity.CustomerPayment;
import com.DK_Soft.Stock_management.repository.CustomerPaymentRepository;
import com.DK_Soft.Stock_management.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerPaymentService {

    private final CustomerPaymentRepository paymentRepository;
    private final CustomerRepository customerRepository;

    public CustomerPaymentDto createPayment(CustomerPaymentDto dto) {
        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));

        CustomerPayment payment = CustomerPayment.builder()
                .customer(customer)
                .amount(dto.getAmount())
                .paymentDate(dto.getPaymentDate())
                .notes(dto.getNotes())
                .build();

        CustomerPayment saved = paymentRepository.save(payment);

        // Update customer balance
        customer.setBalance(customer.getBalance() - dto.getAmount());
        customerRepository.save(customer);

        return toDto(saved);
    }

    public Page<CustomerPaymentDto> getAllPayments(Pageable pageable) {
        return paymentRepository.findAll(pageable).map(this::toDto);
    }

    public Page<CustomerPaymentDto> getPaymentsByCustomer(Integer customerId, Pageable pageable) {
        return paymentRepository.findByCustomerId(customerId, pageable).map(this::toDto);
    }

    public Page<CustomerPaymentDto> searchPayments(String search, Pageable pageable) {
        return paymentRepository.searchPayments(search, pageable).map(this::toDto);
    }

    private CustomerPaymentDto toDto(CustomerPayment payment) {
        return CustomerPaymentDto.builder()
                .id(payment.getId())
                .customerId(payment.getCustomer().getId())
                .customerName(payment.getCustomer().getName())
                .amount(payment.getAmount())
                .paymentDate(payment.getPaymentDate())
                .notes(payment.getNotes())
                .build();
    }
}

