package com.ledgerx.accounting_inventory_service.client;

import com.ledgerx.accounting_inventory_service.dto.CustomerDto;
import org.springframework.stereotype.Component;

@Component
public class CustomerServiceFallback implements CustomerServiceClient {

    @Override
    public CustomerDto getCustomerById(Long id) {
        CustomerDto fallback = new CustomerDto();
        fallback.setId(id);
        fallback.setName("Customer Service Unavailable");
        fallback.setEmail("unavailable@service.com");
        return fallback;
    }

    @Override
    public CustomerDto getCustomerByEmail(String email) {
        CustomerDto fallback = new CustomerDto();
        fallback.setEmail(email);
        fallback.setName("Customer Service Unavailable");
        return fallback;
    }
}