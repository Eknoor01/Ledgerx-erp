package com.ledgerx.company_service.service.impl;

import com.ledgerx.company_service.dto.CompanyDto;
import com.ledgerx.company_service.model.Company;
import com.ledgerx.company_service.model.CompanyStatus;
import com.ledgerx.company_service.exception.CompanyNotFoundException;
import com.ledgerx.company_service.exception.DuplicateCompanyException;
import com.ledgerx.company_service.repo.CompanyRepository;
import com.ledgerx.company_service.service.CompanyService;
import com.ledgerx.company_service.util.CompanyMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CompanyServiceImpl implements CompanyService {

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private CompanyMapper companyMapper;

    @Override
    public CompanyDto createCompany(CompanyDto companyDto) {
        // Check for duplicates
        if (companyRepository.existsByCompanyCode(companyDto.getCompanyCode())) {
            throw new DuplicateCompanyException("Company with code " + companyDto.getCompanyCode() + " already exists");
        }

        if (companyRepository.existsByEmail(companyDto.getEmail())) {
            throw new DuplicateCompanyException("Company with email " + companyDto.getEmail() + " already exists");
        }

        Company company = companyMapper.toEntity(companyDto);
        company.setStatus(CompanyStatus.ACTIVE); // Default status
        Company savedCompany = companyRepository.save(company);
        return companyMapper.toDto(savedCompany);
    }

    @Override
    public CompanyDto updateCompany(Long id, CompanyDto companyDto) {
        Company existingCompany = companyRepository.findById(id)
                .orElseThrow(() -> new CompanyNotFoundException("Company not found with id: " + id));

        // Check for duplicate company code if changed
        if (!existingCompany.getCompanyCode().equals(companyDto.getCompanyCode()) &&
            companyRepository.existsByCompanyCode(companyDto.getCompanyCode())) {
            throw new DuplicateCompanyException("Company with code " + companyDto.getCompanyCode() + " already exists");
        }

        // Check for duplicate email if changed
        if (!existingCompany.getEmail().equals(companyDto.getEmail()) &&
            companyRepository.existsByEmail(companyDto.getEmail())) {
            throw new DuplicateCompanyException("Company with email " + companyDto.getEmail() + " already exists");
        }

        // Update fields
        companyMapper.updateEntityFromDto(companyDto, existingCompany);
        Company updatedCompany = companyRepository.save(existingCompany);
        return companyMapper.toDto(updatedCompany);
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyDto getCompanyById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new CompanyNotFoundException("Company not found with id: " + id));
        return companyMapper.toDto(company);
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyDto getCompanyByCode(String companyCode) {
        Company company = companyRepository.findByCompanyCode(companyCode)
                .orElseThrow(() -> new CompanyNotFoundException("Company not found with code: " + companyCode));
        return companyMapper.toDto(company);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CompanyDto> getAllCompanies(Pageable pageable) {
        Page<Company> companies = companyRepository.findAll(pageable);
        return companies.map(companyMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanyDto> getCompaniesByStatus(CompanyStatus status) {
        List<Company> companies = companyRepository.findByStatus(status);
        return companies.stream()
                .map(companyMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanyDto> searchCompaniesByName(String name) {
        List<Company> companies = companyRepository.findByCompanyNameContainingIgnoreCase(name);
        return companies.stream()
                .map(companyMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanyDto> getCompaniesByIndustry(String industry) {
        List<Company> companies = companyRepository.findByIndustry(industry);
        return companies.stream()
                .map(companyMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteCompany(Long id) {
        if (!companyRepository.existsById(id)) {
            throw new CompanyNotFoundException("Company not found with id: " + id);
        }
        companyRepository.deleteById(id);
    }

    @Override
    public void changeCompanyStatus(Long id, CompanyStatus status) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new CompanyNotFoundException("Company not found with id: " + id));
        company.setStatus(status);
        companyRepository.save(company);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCompanyCode(String companyCode) {
        return companyRepository.existsByCompanyCode(companyCode);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return companyRepository.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public long getCompanyCountByStatus(CompanyStatus status) {
        return companyRepository.countByStatus(status);
    }
}
