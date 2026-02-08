package com.ledgerx.assets_stock_service.controller;

import com.ledgerx.assets_stock_service.model.Assets_Store;
import com.ledgerx.assets_stock_service.service.Assets_StoreService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assets")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8080"})
public class Assets_StoreController {

    private final Assets_StoreService service;

    public Assets_StoreController(Assets_StoreService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Assets_Store> createAsset(@Valid @RequestBody Assets_Store assetsStore) {
        Assets_Store created = service.save(assetsStore);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Assets_Store> updateAsset(@PathVariable Long id,
                                                   @Valid @RequestBody Assets_Store assetsStore) {
        Assets_Store updated = service.update(id, assetsStore);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Assets_Store> getAssetById(@PathVariable Long id) {
        Assets_Store asset = service.getById(id);
        return ResponseEntity.ok(asset);
    }

    @GetMapping
    public ResponseEntity<List<Assets_Store>> getAllAssets() {
        List<Assets_Store> assets = service.getAll();
        return ResponseEntity.ok(assets);
    }

    @GetMapping("/paginated")
    public ResponseEntity<Page<Assets_Store>> getAllAssetsPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ?
                   Sort.by(sortBy).descending() :
                   Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Assets_Store> assets = service.getAllPaginated(pageable);
        return ResponseEntity.ok(assets);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteAsset(@PathVariable Long id) {
        service.deleteById(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Asset deleted successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Assets_Store>> searchAssetsByName(@RequestParam String name) {
        List<Assets_Store> assets = service.searchByName(name);
        return ResponseEntity.ok(assets);
    }

    @GetMapping("/location/{location}")
    public ResponseEntity<List<Assets_Store>> getAssetsByLocation(@PathVariable String location) {
        List<Assets_Store> assets = service.getByLocation(location);
        return ResponseEntity.ok(assets);
    }

    @GetMapping("/count/location/{location}")
    public ResponseEntity<Map<String, Long>> getAssetCountByLocation(@PathVariable String location) {
        long count = service.getCountByLocation(location);
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }
}