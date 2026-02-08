package com.ledgerx.customer_service.service;

import com.ledgerx.customer_service.model.Customer;
import com.ledgerx.customer_service.dto.CompanyDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * CustomerService interface defines all service-level operations for Customer management
 * including CRUD operations and inter-service communication with CompanyService.
 */
public interface CustomerService {

    // CRUD operations
    Customer createCustomer(Customer customer);

    Customer updateCustomer(Long id, Customer customer);

    Customer getCustomerById(Long id);

    Customer getCustomerByEmail(String email);

    List<Customer> getAllCustomers();

    Page<Customer> getAllCustomersPaginated(Pageable pageable);

    List<Customer> getCustomersByCompany(Long companyId);

    List<Customer> searchCustomersByName(String name);

    List<Customer> getCustomersByCity(String city);

    void deleteCustomer(Long id);

    long getCustomerCountByCompany(Long companyId);

    // Inter-service communication using Feign + Circuit Breaker
    CompletableFuture<CompanyDto> getCompanyInfo(Long companyId);

    CompanyDto getCompanyByCode(String companyCode);

    // Convenience method to get company name directly
    String getCompanyName(Long companyId);
}
