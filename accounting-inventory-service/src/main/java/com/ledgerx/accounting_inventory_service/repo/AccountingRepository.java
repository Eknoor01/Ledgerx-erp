package com.ledgerx.accounting_inventory_service.repo;

import com.ledgerx.accounting_inventory_service.model.Accounting;
import com.ledgerx.accounting_inventory_service.model.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AccountingRepository extends JpaRepository<Accounting, Long> {

    List<Accounting> findByCustomerId(Long customerId);

    List<Accounting> findByCompanyId(Long companyId);

    List<Accounting> findByTransactionType(TransactionType transactionType);

    List<Accounting> findByNameContainingIgnoreCase(String name);

    @Query("SELECT SUM(a.amount) FROM Accounting a WHERE a.customerId = :customerId AND a.transactionType = :type")
    BigDecimal getTotalAmountByCustomerAndType(@Param("customerId") Long customerId,
                                              @Param("type") TransactionType type);

    @Query("SELECT a FROM Accounting a WHERE a.createdAt BETWEEN :startDate AND :endDate")
    List<Accounting> findByDateRange(@Param("startDate") LocalDateTime startDate,
                                   @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(a) FROM Accounting a WHERE a.customerId = :customerId")
    long countByCustomerId(@Param("customerId") Long customerId);
}
