package com.ledgerx.assets_stock_service.service;

import com.ledgerx.assets_stock_service.model.Assets_Store;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface Assets_StoreService {
    List<Assets_Store> getAll();

    Page<Assets_Store> getAllPaginated(Pageable pageable);

    Assets_Store save(Assets_Store assetsStore);

    Assets_Store update(Long id, Assets_Store assetsStore);

    Assets_Store getById(Long id);

    void deleteById(Long id);

    List<Assets_Store> searchByName(String name);

    List<Assets_Store> getByLocation(String location);

    long getCountByLocation(String location);
}
