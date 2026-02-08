package com.ledgerx.accounting_inventory_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@EnableDiscoveryClient
public class AccountingInventoryServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AccountingInventoryServiceApplication.class, args);
    }

}
