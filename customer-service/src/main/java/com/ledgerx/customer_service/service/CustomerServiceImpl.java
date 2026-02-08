package com.ledgerx.customer_service.service;

import com.ledgerx.customer_service.model.Customer;
import com.ledgerx.customer_service.repo.CustomerRepository;
import com.ledgerx.customer_service.client.CompanyServiceClient;
import com.ledgerx.customer_service.dto.CompanyDto;
import com.ledgerx.customer_service.exception.CustomerNotFoundException;
import com.ledgerx.customer_service.exception.DuplicateCustomerException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CompanyServiceClient companyServiceClient;

    public CustomerServiceImpl(CustomerRepository customerRepository,
                               CompanyServiceClient companyServiceClient) {
        this.customerRepository = customerRepository;
        this.companyServiceClient = companyServiceClient;
    }

    // ------------------------
    // CRUD Operations
    // ------------------------
    @Override
    public Customer createCustomer(Customer customer) {
        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new DuplicateCustomerException("Customer with email " + customer.getEmail() + " already exists");
        }
        return customerRepository.save(customer);
    }

    @Override
    public Customer updateCustomer(Long id, Customer customer) {
        Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with id: " + id));

        if (!existing.getEmail().equals(customer.getEmail()) &&
                customerRepository.existsByEmail(customer.getEmail())) {
            throw new DuplicateCustomerException("Customer with email " + customer.getEmail() + " already exists");
        }

        existing.setName(customer.getName());
        existing.setEmail(customer.getEmail());
        existing.setPhone(customer.getPhone());
        existing.setAddress(customer.getAddress());
        existing.setCity(customer.getCity());
        existing.setState(customer.getState());
        existing.setCountry(customer.getCountry());
        existing.setCompanyId(customer.getCompanyId());

        return customerRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Customer getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found with email: " + email));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Customer> getAllCustomersPaginated(Pageable pageable) {
        return customerRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customer> getCustomersByCompany(Long companyId) {
        return customerRepository.findByCompanyId(companyId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customer> searchCustomersByName(String name) {
        return customerRepository.findByNameContainingIgnoreCase(name);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Customer> getCustomersByCity(String city) {
        return customerRepository.findByCity(city);
    }

    @Override
    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new CustomerNotFoundException("Customer not found with id: " + id);
        }
        customerRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long getCustomerCountByCompany(Long companyId) {
        return customerRepository.countByCompanyId(companyId);
    }

    // ------------------------
    // Inter-Service Calls
    // ------------------------
    @Override
    @CircuitBreaker(name = "company-service", fallbackMethod = "getCompanyFallback")
    @Retry(name = "company-service")
    @TimeLimiter(name = "company-service")
    public CompletableFuture<CompanyDto> getCompanyInfo(Long companyId) {
        return CompletableFuture.supplyAsync(() -> companyServiceClient.getCompanyById(companyId));
    }

    @Override
    @CircuitBreaker(name = "company-service", fallbackMethod = "getCompanyByCodeFallback")
    @Retry(name = "company-service")
    public CompanyDto getCompanyByCode(String companyCode) {
        return companyServiceClient.getCompanyByCode(companyCode);
    }

    @Override
    public String getCompanyName(Long companyId) {
        try {
            return getCompanyInfo(companyId).join().getCompanyName();
        } catch (Exception ex) {
            return "Company Service Temporarily Unavailable";
        }
    }

    // ------------------------
    // Fallback Methods
    // ------------------------
    public CompletableFuture<CompanyDto> getCompanyFallback(Long companyId, Exception ex) {
        CompanyDto fallback = new CompanyDto();
        fallback.setId(companyId);
        fallback.setCompanyName("Company Service Temporarily Unavailable");
        fallback.setCompanyCode("FALLBACK");
        return CompletableFuture.completedFuture(fallback);
    }

    public CompanyDto getCompanyByCodeFallback(String companyCode, Exception ex) {
        CompanyDto fallback = new CompanyDto();
        fallback.setCompanyCode(companyCode);
        fallback.setCompanyName("Company Service Temporarily Unavailable");
        return fallback;
    }
}
