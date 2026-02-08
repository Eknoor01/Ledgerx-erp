package com.ledgerx.accounting_inventory_service.client;

import com.ledgerx.accounting_inventory_service.dto.CompanyDto;
import org.springframework.stereotype.Component;

@Component
public class CompanyServiceFallback implements CompanyServiceClient {

    @Override
    public CompanyDto getCompanyById(Long id) {
        CompanyDto fallbackCompany = new CompanyDto();
        fallbackCompany.setId(id);
        fallbackCompany.setCompanyName("Company Service Unavailable");
        fallbackCompany.setCompanyCode("UNAVAILABLE");
        fallbackCompany.setEmail("unavailable@service.com");
        return fallbackCompany;
    }

    @Override
    public CompanyDto getCompanyByCode(String companyCode) {
        CompanyDto fallbackCompany = new CompanyDto();
        fallbackCompany.setCompanyCode(companyCode);
        fallbackCompany.setCompanyName("Company Service Unavailable");
        fallbackCompany.setEmail("unavailable@service.com");
        return fallbackCompany;
    }
}

