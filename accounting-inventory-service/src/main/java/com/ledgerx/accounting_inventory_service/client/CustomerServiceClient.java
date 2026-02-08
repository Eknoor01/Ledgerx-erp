package com.ledgerx.accounting_inventory_service.client;


import com.ledgerx.accounting_inventory_service.dto.CustomerDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "customer-service", fallback = CustomerServiceFallback.class)
public interface CustomerServiceClient {

    @GetMapping("/api/customers/{id}")
    CustomerDto getCustomerById(@PathVariable("id") Long id);

    @GetMapping("/api/customers/email/{email}")
    CustomerDto getCustomerByEmail(@PathVariable("email") String email);
}
