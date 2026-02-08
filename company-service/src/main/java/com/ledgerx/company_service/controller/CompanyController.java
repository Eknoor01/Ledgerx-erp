package com.ledgerx.company_service.controller;

import com.ledgerx.company_service.dto.CompanyDto;
import com.ledgerx.company_service.model.CompanyStatus;
import com.ledgerx.company_service.service.CompanyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/companies")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8080"})
public class CompanyController {

    @Autowired
    private CompanyService companyService;

    @PostMapping
    public ResponseEntity<CompanyDto> createCompany(@Valid @RequestBody CompanyDto companyDto) {
        CompanyDto createdCompany = companyService.createCompany(companyDto);
        return new ResponseEntity<>(createdCompany, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CompanyDto> updateCompany(@PathVariable Long id,
                                                   @Valid @RequestBody CompanyDto companyDto) {
        CompanyDto updatedCompany = companyService.updateCompany(id, companyDto);
        return ResponseEntity.ok(updatedCompany);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompanyDto> getCompanyById(@PathVariable Long id) {
        CompanyDto company = companyService.getCompanyById(id);
        return ResponseEntity.ok(company);
    }

    @GetMapping("/code/{companyCode}")
    public ResponseEntity<CompanyDto> getCompanyByCode(@PathVariable String companyCode) {
        CompanyDto company = companyService.getCompanyByCode(companyCode);
        return ResponseEntity.ok(company);
    }

    @GetMapping
    public ResponseEntity<Page<CompanyDto>> getAllCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                   Sort.by(sortBy).descending() :
                   Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<CompanyDto> companies = companyService.getAllCompanies(pageable);
        return ResponseEntity.ok(companies);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<CompanyDto>> getCompaniesByStatus(@PathVariable CompanyStatus status) {
        List<CompanyDto> companies = companyService.getCompaniesByStatus(status);
        return ResponseEntity.ok(companies);
    }

    @GetMapping("/search")
    public ResponseEntity<List<CompanyDto>> searchCompaniesByName(@RequestParam String name) {
        List<CompanyDto> companies = companyService.searchCompaniesByName(name);
        return ResponseEntity.ok(companies);
    }

    @GetMapping("/industry/{industry}")
    public ResponseEntity<List<CompanyDto>> getCompaniesByIndustry(@PathVariable String industry) {
        List<CompanyDto> companies = companyService.getCompaniesByIndustry(industry);
        return ResponseEntity.ok(companies);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteCompany(@PathVariable Long id) {
        companyService.deleteCompany(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Company deleted successfully");
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Map<String, String>> changeCompanyStatus(@PathVariable Long id,
                                                                  @RequestParam CompanyStatus status) {
        companyService.changeCompanyStatus(id, status);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Company status updated successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/exists/code/{companyCode}")
    public ResponseEntity<Map<String, Boolean>> checkCompanyCodeExists(@PathVariable String companyCode) {
        boolean exists = companyService.existsByCompanyCode(companyCode);
        Map<String, Boolean> response = new HashMap<>();
        response.put("exists", exists);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/exists/email/{email}")
    public ResponseEntity<Map<String, Boolean>> checkEmailExists(@PathVariable String email) {
        boolean exists = companyService.existsByEmail(email);
        Map<String, Boolean> response = new HashMap<>();
        response.put("exists", exists);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/count/status/{status}")
    public ResponseEntity<Map<String, Long>> getCompanyCountByStatus(@PathVariable CompanyStatus status) {
        long count = companyService.getCompanyCountByStatus(status);
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }
}