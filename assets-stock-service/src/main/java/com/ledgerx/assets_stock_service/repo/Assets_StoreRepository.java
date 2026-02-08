package com.ledgerx.assets_stock_service.repo;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.ledgerx.assets_stock_service.model.Assets_Store;
import java.util.List;

@Repository
public interface Assets_StoreRepository extends JpaRepository<Assets_Store, Long> {

    List<Assets_Store> findByNameContainingIgnoreCase(String name);

    List<Assets_Store> findByLocation(String location);

    @Query("SELECT a FROM Assets_Store a WHERE a.location = :location AND a.name LIKE %:name%")
    List<Assets_Store> findByLocationAndNameContaining(@Param("location") String location,
    @Param("name") String name);

    boolean existsByName(String name);

    @Query("SELECT COUNT(a) FROM Assets_Store a WHERE a.location = :location")
    long countByLocation(@Param("location") String location);
}
