package com.DK_Soft.Stock_management.service;

import com.DK_Soft.Stock_management.dto.CustomerDto;
import com.DK_Soft.Stock_management.dto.PageResponse;
import com.DK_Soft.Stock_management.dto.TopCustomerDto;
import com.DK_Soft.Stock_management.entity.Customer;
import com.DK_Soft.Stock_management.mapper.CustomerMapper;
import com.DK_Soft.Stock_management.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerDto save(CustomerDto customerDto) {
        Customer customer = customerMapper.toEntity(customerDto);
        Customer savedCustomer = customerRepository.save(customer);
        return customerMapper.toDto(savedCustomer);
    }

    public CustomerDto findById(Integer id) {
        return customerRepository.findById(id)
                .map(customerMapper::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Client non trouvé avec l'ID: " + id));
    }

    public PageResponse<CustomerDto> findAllCustomers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Customer> customers = customerRepository.findAll(pageable);
        List<CustomerDto> customerDtos = customers.stream()
                .map(customerMapper::toDto)
                .toList();

        return PageResponse.<CustomerDto>builder()
                .content(customerDtos)
                .number(customers.getNumber())
                .size(customers.getSize())
                .totalElements(customers.getTotalElements())
                .totalPages(customers.getTotalPages())
                .first(customers.isFirst())
                .last(customers.isLast())
                .build();
    }

    public PageResponse<CustomerDto> findCustomersByKeyword(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Customer> customers = customerRepository.findByKeyword(keyword, pageable);
        List<CustomerDto> customerDtos = customers.stream()
                .map(customerMapper::toDto)
                .toList();

        return PageResponse.<CustomerDto>builder()
                .content(customerDtos)
                .number(customers.getNumber())
                .size(customers.getSize())
                .totalElements(customers.getTotalElements())
                .totalPages(customers.getTotalPages())
                .first(customers.isFirst())
                .last(customers.isLast())
                .build();
    }

    public CustomerDto update(CustomerDto customerDto) {
        Customer existingCustomer = customerRepository.findById(customerDto.getId())
                .orElseThrow(() -> new IllegalArgumentException("Client non trouvé avec l'ID: " + customerDto.getId()));

        existingCustomer.setName(customerDto.getName());
        existingCustomer.setPhone(customerDto.getPhone());
        existingCustomer.setAddress(customerDto.getAddress());
        existingCustomer.setCity(customerDto.getCity());

        Customer updatedCustomer = customerRepository.save(existingCustomer);
        return customerMapper.toDto(updatedCustomer);
    }

    public void delete(Integer id) {
        if (!customerRepository.existsById(id)) {
            throw new IllegalArgumentException("Client non trouvé avec l'ID: " + id);
        }
        customerRepository.deleteById(id);
    }

    public List<CustomerDto> findAll() {
        return customerRepository.findAll()
                .stream()
                .map(customerMapper::toDto)
                .toList();
    }

    public Page<CustomerDto> findAll(Pageable pageable) {
        return customerRepository.findAll(pageable).map(customerMapper::toDto);
    }

    public Page<CustomerDto> searchCustomers(String search, Pageable pageable) {
        return customerRepository.findByKeyword(search, pageable).map(customerMapper::toDto);
    }

    public List<TopCustomerDto> getCustomersWithUnpaidAmounts() {
        List<Object[]> results = customerRepository.findCustomersWithUnpaidAmounts();
        return results.stream()
                .map(result -> {
                    Customer customer = (Customer) result[0];
                    BigDecimal totalAmount = (BigDecimal) result[1];
                    return TopCustomerDto.builder()
                            .customerId(customer.getId())
                            .customerName(customer.getName())
                            .customerEmail(null)
                            .totalAmount(totalAmount)
                            .build();
                })
                .toList();
    }

    public List<TopCustomerDto> getTopCustomersByMonth(int month, int year) {
        List<Object[]> results = customerRepository.findTopCustomersByMonth(month, year);
        return results.stream()
                .map(result -> {
                    Customer customer = (Customer) result[0];
                    BigDecimal totalAmount = (BigDecimal) result[1];
                    return TopCustomerDto.builder()
                            .customerId(customer.getId())
                            .customerName(customer.getName())
                            .customerEmail(null)
                            .totalAmount(totalAmount)
                            .month(month)
                            .year(year)
                            .build();
                })
                .toList();
    }

    public Double getTotalBalance() {
        List<Customer> customers = customerRepository.findAll();
        return customers.stream()
                .mapToDouble(Customer::getBalance)
                .sum();
    }
}
