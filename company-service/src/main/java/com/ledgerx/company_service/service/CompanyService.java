package com.ledgerx.company_service.service;

import com.ledgerx.company_service.dto.CompanyDto;
import com.ledgerx.company_service.model.CompanyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CompanyService {

    CompanyDto createCompany(CompanyDto companyDto);

    CompanyDto updateCompany(Long id, CompanyDto companyDto);

    CompanyDto getCompanyById(Long id);

    CompanyDto getCompanyByCode(String companyCode);

    Page<CompanyDto> getAllCompanies(Pageable pageable);

    List<CompanyDto> getCompaniesByStatus(CompanyStatus status);

    List<CompanyDto> searchCompaniesByName(String name);

    List<CompanyDto> getCompaniesByIndustry(String industry);

    void deleteCompany(Long id);

    void changeCompanyStatus(Long id, CompanyStatus status);

    boolean existsByCompanyCode(String companyCode);

    boolean existsByEmail(String email);

    long getCompanyCountByStatus(CompanyStatus status);
}
