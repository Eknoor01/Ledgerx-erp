package com.ledgerx.assets_stock_service.exception;

public class DuplicateAssetException extends RuntimeException {
    public DuplicateAssetException(String message) {
        super(message);
    }
}