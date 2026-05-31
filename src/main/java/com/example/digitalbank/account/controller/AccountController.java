package com.example.digitalbank.account.controller;

import com.example.digitalbank.account.dto.AccountCreateRequest;
import com.example.digitalbank.account.dto.AccountResponse;
import com.example.digitalbank.account.service.AccountService;
import com.example.digitalbank.transaction.dto.TransactionResponse;
import com.example.digitalbank.transaction.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;
    private final TransactionService transactionService;

    public AccountController(AccountService accountService, TransactionService transactionService) {
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    @Operation(summary = "Criar nova conta")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse create(@Valid @RequestBody AccountCreateRequest request) {
        return accountService.create(request);
    }

    @Operation(summary = "Listar contas")
    @GetMapping
    public List<AccountResponse> findAll() {
        return accountService.findAll();
    }

    @Operation(summary = "Buscar conta por ID")
    @GetMapping("/{id}")
    public AccountResponse findById(@PathVariable Long id) {
        return accountService.findById(id);
    }

    @Operation(summary = "Listar movimentações de uma conta")
    @GetMapping("/{id}/transactions")
    public List<TransactionResponse> findTransactionsByAccountId(@PathVariable("id") Long accountId) {
        return transactionService.findByAccountId(accountId);
    }
}
