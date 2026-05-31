package com.example.digitalbank.exception;

public class TransferNotFoundException extends BusinessException {

    public TransferNotFoundException(Long transferId) {
        super("Transferência não encontrada para id: " + transferId);
    }
}
