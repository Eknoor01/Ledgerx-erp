package com.ledgerx.accounting_inventory_service.controller;

import com.ledgerx.accounting_inventory_service.model.Accounting;
import com.ledgerx.accounting_inventory_service.model.TransactionType;
import com.ledgerx.accounting_inventory_service.service.AccountingService;
import com.ledgerx.accounting_inventory_service.dto.CustomerDto;
import com.ledgerx.accounting_inventory_service.dto.CompanyDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/accounting")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8080"})
public class AccountingController {

    private final AccountingService accountingService;

    public AccountingController(AccountingService accountingService) {
        this.accountingService = accountingService;
    }

    // Existing CRUD endpoints... (keeping them as they were)
    @PostMapping
    public ResponseEntity<Accounting> createRecord(@Valid @RequestBody Accounting accounting) {
        Accounting created = accountingService.createRecord(accounting);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Accounting> updateRecord(@PathVariable Long id,
                                                 @Valid @RequestBody Accounting accounting) {
        Accounting updated = accountingService.updateRecord(id, accounting);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Accounting> getRecordById(@PathVariable Long id) {
        Accounting record = accountingService.getById(id);
        return ResponseEntity.ok(record);
    }

    @GetMapping
    public ResponseEntity<List<Accounting>> getAllRecords() {
        List<Accounting> records = accountingService.getAll();
        return ResponseEntity.ok(records);
    }

    @GetMapping("/paginated")
    public ResponseEntity<Page<Accounting>> getAllRecordsPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                   Sort.by(sortBy).descending() :
                   Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Accounting> records = accountingService.getAllPaginated(pageable);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Accounting>> getRecordsByCustomer(@PathVariable Long customerId) {
        List<Accounting> records = accountingService.getByCustomer(customerId);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<Accounting>> getRecordsByCompany(@PathVariable Long companyId) {
        List<Accounting> records = accountingService.getByCompany(companyId);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/type/{transactionType}")
    public ResponseEntity<List<Accounting>> getRecordsByType(@PathVariable TransactionType transactionType) {
        List<Accounting> records = accountingService.getByTransactionType(transactionType);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Accounting>> searchRecordsByName(@RequestParam String name) {
        List<Accounting> records = accountingService.searchByName(name);
        return ResponseEntity.ok(records);
    }

    @GetMapping("/total/customer/{customerId}/type/{transactionType}")
    public ResponseEntity<Map<String, BigDecimal>> getTotalByCustomerAndType(
            @PathVariable Long customerId,
            @PathVariable TransactionType transactionType) {
        BigDecimal total = accountingService.getTotalAmountByCustomerAndType(customerId, transactionType);
        Map<String, BigDecimal> response = new HashMap<>();
        response.put("total", total);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<Accounting>> getRecordsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<Accounting> records = accountingService.getByDateRange(startDate, endDate);
        return ResponseEntity.ok(records);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteRecord(@PathVariable Long id) {
        accountingService.deleteRecord(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Accounting record deleted successfully");
        return ResponseEntity.ok(response);
    }

    // Enhanced endpoint with Feign Clients and Circuit Breakers
    @GetMapping("/{recordId}/full-details")
    public ResponseEntity<Map<String, Object>> getRecordWithFullDetails(@PathVariable Long recordId) {
        Accounting record = accountingService.getById(recordId);

        try {
            CompletableFuture<CustomerDto> customerFuture = accountingService.getCustomerInfo(record.getCustomerId());
            CompletableFuture<CompanyDto> companyFuture = accountingService.getCompanyInfo(record.getCompanyId());

            // Wait for both services to respond
            CustomerDto customer = customerFuture.get();
            CompanyDto company = companyFuture.get();

            Map<String, Object> response = new HashMap<>();
            response.put("accounting", record);
            response.put("customer", customer);
            response.put("company", company);
            response.put("status", "All services available");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("accounting", record);
            response.put("error", "One or more services temporarily unavailable");
            response.put("message", "Circuit breaker activated or timeout occurred");

            return ResponseEntity.ok(response);
        }
    }

    // Test circuit breaker functionality
    @GetMapping("/test/circuit-breaker/{recordId}")
    public ResponseEntity<Map<String, String>> testCircuitBreaker(@PathVariable Long recordId) {
        Accounting record = accountingService.getById(recordId);

        Map<String, String> response = new HashMap<>();
        response.put("recordName", record.getName());
        response.put("amount", record.getAmount().toString());

        try {
            CustomerDto customer = accountingService.getCustomerInfo(record.getCustomerId()).get();
            response.put("customerName", customer.getName());
            response.put("customerService", "Available");
        } catch (Exception e) {
            response.put("customerName", "Service Unavailable");
            response.put("customerService", "Circuit Breaker Activated");
        }

        try {
            CompanyDto company = accountingService.getCompanyInfo(record.getCompanyId()).get();
            response.put("companyName", company.getCompanyName());
            response.put("companyService", "Available");
        } catch (Exception e) {
            response.put("companyName", "Service Unavailable");
            response.put("companyService", "Circuit Breaker Activated");
        }

        return ResponseEntity.ok(response);
    }
}