package com.example.digitalbank.exception;

public class AccountNotFoundException extends BusinessException {

    public AccountNotFoundException(Long accountId) {
        super("Conta não encontrada para id: " + accountId);
    }
}
