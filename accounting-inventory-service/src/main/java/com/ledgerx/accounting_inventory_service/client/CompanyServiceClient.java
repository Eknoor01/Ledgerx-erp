package com.ledgerx.accounting_inventory_service.client;

import com.ledgerx.accounting_inventory_service.dto.CompanyDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "company-service", fallback = CompanyServiceFallback.class)
public interface CompanyServiceClient {

    @GetMapping("/api/companies/{id}")
    CompanyDto getCompanyById(@PathVariable("id") Long id);

    @GetMapping("/api/companies/code/{companyCode}")
    CompanyDto getCompanyByCode(@PathVariable("companyCode") String companyCode);
}