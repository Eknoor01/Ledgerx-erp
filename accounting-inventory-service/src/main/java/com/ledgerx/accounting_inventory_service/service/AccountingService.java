package com.ledgerx.accounting_inventory_service.service;

import com.ledgerx.accounting_inventory_service.model.Accounting;
import com.ledgerx.accounting_inventory_service.model.TransactionType;
import com.ledgerx.accounting_inventory_service.repo.AccountingRepository;
import com.ledgerx.accounting_inventory_service.client.CustomerServiceClient;
import com.ledgerx.accounting_inventory_service.client.CompanyServiceClient;
import com.ledgerx.accounting_inventory_service.dto.CustomerDto;
import com.ledgerx.accounting_inventory_service.dto.CompanyDto;
import com.ledgerx.accounting_inventory_service.exception.AccountingNotFoundException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@Transactional
public class AccountingService {
    private final AccountingRepository repo;
    private final CustomerServiceClient customerServiceClient;
    private final CompanyServiceClient companyServiceClient;

    public AccountingService(AccountingRepository repo,
                           CustomerServiceClient customerServiceClient,
                           CompanyServiceClient companyServiceClient) {
        this.repo = repo;
        this.customerServiceClient = customerServiceClient;
        this.companyServiceClient = companyServiceClient;
    }
  public Accounting createRecord(Accounting accounting) {
        return repo.save(accounting);
    }

    public Accounting updateRecord(Long id, Accounting accounting) {
        Accounting existing = repo.findById(id)
                .orElseThrow(() -> new AccountingNotFoundException("Accounting record not found with id: " + id));

        existing.setName(accounting.getName());
        existing.setAmount(accounting.getAmount());
        existing.setTransactionType(accounting.getTransactionType());
        existing.setDescription(accounting.getDescription());
        existing.setCustomerId(accounting.getCustomerId());
        existing.setCompanyId(accounting.getCompanyId());

        return repo.save(existing);
    }

    @Transactional(readOnly = true)
    public Accounting getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new AccountingNotFoundException("Accounting record not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Accounting> getAll() {
        return repo.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Accounting> getAllPaginated(Pageable pageable) {
        return repo.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public List<Accounting> getByCustomer(Long customerId) {
        return repo.findByCustomerId(customerId);
    }

    @Transactional(readOnly = true)
    public List<Accounting> getByCompany(Long companyId) {
        return repo.findByCompanyId(companyId);
    }

    @Transactional(readOnly = true)
    public List<Accounting> getByTransactionType(TransactionType type) {
        return repo.findByTransactionType(type);
    }

    @Transactional(readOnly = true)
    public List<Accounting> searchByName(String name) {
        return repo.findByNameContainingIgnoreCase(name);
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalAmountByCustomerAndType(Long customerId, TransactionType type) {
        BigDecimal total = repo.getTotalAmountByCustomerAndType(customerId, type);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public List<Accounting> getByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return repo.findByDateRange(startDate, endDate);
    }

    public void deleteRecord(Long id) {
        if (!repo.existsById(id)) {
            throw new AccountingNotFoundException("Accounting record not found with id: " + id);
        }
        repo.deleteById(id);
    }

    // Enhanced Service-to-Service Communication with Circuit Breakers
    @CircuitBreaker(name = "customer-service", fallbackMethod = "getCustomerFallback")
    @Retry(name = "customer-service")
    @TimeLimiter(name = "customer-service")
    public CompletableFuture<CustomerDto> getCustomerInfo(Long customerId) {
        return CompletableFuture.supplyAsync(() -> customerServiceClient.getCustomerById(customerId));
    }

    @CircuitBreaker(name = "company-service", fallbackMethod = "getCompanyFallback")
    @Retry(name = "company-service")
    @TimeLimiter(name = "company-service")
    public CompletableFuture<CompanyDto> getCompanyInfo(Long companyId) {
        return CompletableFuture.supplyAsync(() -> companyServiceClient.getCompanyById(companyId));
    }

    // Fallback methods
    public CompletableFuture<CustomerDto> getCustomerFallback(Long customerId, Exception ex) {
        CustomerDto fallback = new CustomerDto();
        fallback.setId(customerId);
        fallback.setName("Customer Service Temporarily Unavailable");
        fallback.setEmail("fallback@customer.com");
        return CompletableFuture.completedFuture(fallback);
    }

    public CompletableFuture<CompanyDto> getCompanyFallback(Long companyId, Exception ex) {
        CompanyDto fallback = new CompanyDto();
        fallback.setId(companyId);
        fallback.setCompanyName("Company Service Temporarily Unavailable");
        fallback.setCompanyCode("FALLBACK");
        return CompletableFuture.completedFuture(fallback);
    }
}