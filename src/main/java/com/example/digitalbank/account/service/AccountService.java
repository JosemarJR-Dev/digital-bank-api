package com.example.digitalbank.account.service;

import com.example.digitalbank.account.dto.AccountCreateRequest;
import com.example.digitalbank.account.dto.AccountResponse;
import com.example.digitalbank.account.entity.Account;
import com.example.digitalbank.account.repository.AccountRepository;
import com.example.digitalbank.exception.AccountNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public AccountResponse create(AccountCreateRequest request) {
        Account account = new Account(request.name(), request.initialBalance());
        Account saved = accountRepository.save(account);
        return toResponse(saved);
    }

    public List<AccountResponse> findAll() {
        return accountRepository.findAll().stream().map(this::toResponse).toList();
    }

    public AccountResponse findById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
        return toResponse(account);
    }

    public boolean existsById(Long id) {
        return accountRepository.existsById(id);
    }

    private AccountResponse toResponse(Account account) {
        return new AccountResponse(account.getId(), account.getName(), account.getBalance());
    }
}
