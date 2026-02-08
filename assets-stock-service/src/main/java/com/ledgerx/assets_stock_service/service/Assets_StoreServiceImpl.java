package com.ledgerx.assets_stock_service.service;

import com.ledgerx.assets_stock_service.model.Assets_Store;
import com.ledgerx.assets_stock_service.repo.Assets_StoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class Assets_StoreServiceImpl implements Assets_StoreService {

    private final Assets_StoreRepository repo;

    public Assets_StoreServiceImpl(Assets_StoreRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Assets_Store> getAll() {
        return repo.findAll();
    }

    @Override
    public Page<Assets_Store> getAllPaginated(Pageable pageable) {
        return repo.findAll(pageable);
    }

    @Override
    public Assets_Store save(Assets_Store assetsStore) {
        return repo.save(assetsStore);
    }

   @Override
    public Assets_Store update(Long id, Assets_Store assetsStore) {
        Assets_Store existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Asset not found"));

        existing.setName(assetsStore.getName());
        existing.setLocation(assetsStore.getLocation());
        existing.setDescription(assetsStore.getDescription());
        existing.setUpdatedAt(LocalDateTime.now());

        return repo.save(existing);
    }

    @Override
    public Assets_Store getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Asset not found with id " + id));
    }

    @Override
    public void deleteById(Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("Asset not found with id " + id);
        }
        repo.deleteById(id);
    }

    @Override
    public List<Assets_Store> searchByName(String name) {
        return repo.findByNameContainingIgnoreCase(name);
    }

    @Override
    public List<Assets_Store> getByLocation(String location) {
        return repo.findByLocation(location);
    }

    @Override
    public long getCountByLocation(String location) {
        return repo.countByLocation(location);
    }
}
