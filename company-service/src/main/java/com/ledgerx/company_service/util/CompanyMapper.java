package com.ledgerx.company_service.util;

import com.ledgerx.company_service.dto.CompanyDto;
import com.ledgerx.company_service.model.Company;
import org.springframework.stereotype.Component;

@Component
public class CompanyMapper {

    public CompanyDto toDto(Company company) {
        if (company == null) {
            return null;
        }

        CompanyDto dto = new CompanyDto();
        dto.setId(company.getId());
        dto.setCompanyCode(company.getCompanyCode());
        dto.setCompanyName(company.getCompanyName());
        dto.setDescription(company.getDescription());
        dto.setIndustry(company.getIndustry());
        dto.setEmail(company.getEmail());
        dto.setPhone(company.getPhone());
        dto.setAddress(company.getAddress());
        dto.setCity(company.getCity());
        dto.setState(company.getState());
        dto.setCountry(company.getCountry());
        dto.setZipCode(company.getZipCode());
        dto.setStatus(company.getStatus());
        dto.setCreatedAt(company.getCreatedAt());
        dto.setUpdatedAt(company.getUpdatedAt());

        return dto;
    }

    public Company toEntity(CompanyDto dto) {
        if (dto == null) {
            return null;
        }

        Company company = new Company();
        company.setId(dto.getId());
        company.setCompanyCode(dto.getCompanyCode());
        company.setCompanyName(dto.getCompanyName());
        company.setDescription(dto.getDescription());
        company.setIndustry(dto.getIndustry());
        company.setEmail(dto.getEmail());
        company.setPhone(dto.getPhone());
        company.setAddress(dto.getAddress());
        company.setCity(dto.getCity());
        company.setState(dto.getState());
        company.setCountry(dto.getCountry());
        company.setZipCode(dto.getZipCode());
        company.setStatus(dto.getStatus());
        company.setCreatedAt(dto.getCreatedAt());
        company.setUpdatedAt(dto.getUpdatedAt());

        return company;
    }

    public void updateEntityFromDto(CompanyDto dto, Company entity) {
        if (dto == null || entity == null) {
            return;
        }

        if (dto.getCompanyCode() != null) {
            entity.setCompanyCode(dto.getCompanyCode());
        }
        if (dto.getCompanyName() != null) {
            entity.setCompanyName(dto.getCompanyName());
        }
        if (dto.getDescription() != null) {
            entity.setDescription(dto.getDescription());
        }
        if (dto.getIndustry() != null) {
            entity.setIndustry(dto.getIndustry());
        }
        if (dto.getEmail() != null) {
            entity.setEmail(dto.getEmail());
        }
        if (dto.getPhone() != null) {
            entity.setPhone(dto.getPhone());
        }
        if (dto.getAddress() != null) {
            entity.setAddress(dto.getAddress());
        }
        if (dto.getCity() != null) {
            entity.setCity(dto.getCity());
        }
        if (dto.getState() != null) {
            entity.setState(dto.getState());
        }
        if (dto.getCountry() != null) {
            entity.setCountry(dto.getCountry());
        }
        if (dto.getZipCode() != null) {
            entity.setZipCode(dto.getZipCode());
        }
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
    }
}