package com.DK_Soft.Stock_management.service;

import com.DK_Soft.Stock_management.dto.SupplierPaymentDto;
import com.DK_Soft.Stock_management.entity.Supplier;
import com.DK_Soft.Stock_management.entity.SupplierPayment;
import com.DK_Soft.Stock_management.repository.SupplierPaymentRepository;
import com.DK_Soft.Stock_management.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SupplierPaymentService {

    private final SupplierPaymentRepository paymentRepository;
    private final SupplierRepository supplierRepository;

    public SupplierPaymentDto createPayment(SupplierPaymentDto dto) {
        Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                .orElseThrow(() -> new IllegalArgumentException("Supplier not found"));

        SupplierPayment payment = SupplierPayment.builder()
                .supplier(supplier)
                .amount(dto.getAmount())
                .paymentDate(dto.getPaymentDate())
                .notes(dto.getNotes())
                .build();

        SupplierPayment saved = paymentRepository.save(payment);

        // Update supplier balance
        supplier.setBalance(supplier.getBalance() - dto.getAmount());
        supplierRepository.save(supplier);

        return toDto(saved);
    }

    public Page<SupplierPaymentDto> getAllPayments(Pageable pageable) {
        return paymentRepository.findAll(pageable).map(this::toDto);
    }

    public Page<SupplierPaymentDto> getPaymentsBySupplier(Integer supplierId, Pageable pageable) {
        return paymentRepository.findBySupplierId(supplierId, pageable).map(this::toDto);
    }

    public Page<SupplierPaymentDto> searchPayments(String search, Pageable pageable) {
        return paymentRepository.searchPayments(search, pageable).map(this::toDto);
    }

    private SupplierPaymentDto toDto(SupplierPayment payment) {
        return SupplierPaymentDto.builder()
                .id(payment.getId())
                .supplierId(payment.getSupplier().getId())
                .supplierName(payment.getSupplier().getName())
                .amount(payment.getAmount())
                .paymentDate(payment.getPaymentDate())
                .notes(payment.getNotes())
                .build();
    }
}

