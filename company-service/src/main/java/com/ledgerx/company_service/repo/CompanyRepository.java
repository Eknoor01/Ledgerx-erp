package com.ledgerx.company_service.repo;
import com.ledgerx.company_service.model.Company;
import com.ledgerx.company_service.model.CompanyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByCompanyCode(String companyCode);

    List<Company> findByStatus(CompanyStatus status);

    List<Company> findByIndustry(String industry);

    List<Company> findByCompanyNameContainingIgnoreCase(String name);

    @Query("SELECT c FROM Company c WHERE c.city = :city AND c.status = :status")
    List<Company> findByLocationAndStatus(@Param("city") String city, @Param("status") CompanyStatus status);

    boolean existsByCompanyCode(String companyCode);

    boolean existsByEmail(String email);

    @Query("SELECT COUNT(c) FROM Company c WHERE c.status = :status")
    long countByStatus(@Param("status") CompanyStatus status);
}