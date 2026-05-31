package com.example.digitalbank.exception;

public class InsufficientBalanceException extends BusinessException {

    public InsufficientBalanceException(Long accountId) {
        super("Saldo insuficiente para a conta de id: " + accountId);
    }
}
