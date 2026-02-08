package com.ledgerx.customer_service.repo;

import com.ledgerx.customer_service.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmail(String email);

    List<Customer> findByCompanyId(Long companyId);

    List<Customer> findByNameContainingIgnoreCase(String name);

    List<Customer> findByCity(String city);

    boolean existsByEmail(String email);

    @Query("SELECT COUNT(c) FROM Customer c WHERE c.companyId = :companyId")
    long countByCompanyId(@Param("companyId") Long companyId);
}