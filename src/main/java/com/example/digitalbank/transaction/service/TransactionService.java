package com.example.digitalbank.transaction.service;

import com.example.digitalbank.account.service.AccountService;
import com.example.digitalbank.exception.AccountNotFoundException;
import com.example.digitalbank.transaction.dto.TransactionResponse;
import com.example.digitalbank.transaction.entity.Transaction;
import com.example.digitalbank.transaction.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountService accountService;

    public TransactionService(TransactionRepository transactionRepository, AccountService accountService) {
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
    }

    public List<TransactionResponse> findByAccountId(Long accountId) {
        if (!accountService.existsById(accountId)) {
            throw new AccountNotFoundException(accountId);
        }
        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getAccount().getId(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getDescription(),
                transaction.getCreatedAt(),
                transaction.getTransfer() != null ? transaction.getTransfer().getId() : null
        );
    }
}
