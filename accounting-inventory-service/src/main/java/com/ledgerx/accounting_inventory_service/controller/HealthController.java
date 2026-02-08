package com.ledgerx.accounting_inventory_service.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/accounting-inventory")
public class HealthController {

    @Value("${server.port}")
    private String port;

    @Value("${spring.application.name}")
    private String applicationName;

    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> status = new HashMap<>();
        status.put("service", applicationName);
        status.put("port", port);
        status.put("status", "UP");
        status.put("message", "Accounting Inventory Service is running successfully!");
        return status;
    }

    @GetMapping("/info")
    public Map<String, String> info() {
        Map<String, String> info = new HashMap<>();
        info.put("service", applicationName);
        info.put("description", "Handles accounting and inventory operations");
        info.put("version", "1.0.0");
        return info;
    }
}