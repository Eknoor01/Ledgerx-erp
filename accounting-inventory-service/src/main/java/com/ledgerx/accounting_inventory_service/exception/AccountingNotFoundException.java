package com.ledgerx.accounting_inventory_service.exception;

public class AccountingNotFoundException extends RuntimeException {
    public AccountingNotFoundException(String message) {
        super(message);
    }
}