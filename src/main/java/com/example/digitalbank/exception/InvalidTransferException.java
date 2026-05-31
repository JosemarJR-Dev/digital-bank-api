package com.example.digitalbank.exception;

public class InvalidTransferException extends BusinessException {

    public InvalidTransferException(String message) {
        super(message);
    }
}
