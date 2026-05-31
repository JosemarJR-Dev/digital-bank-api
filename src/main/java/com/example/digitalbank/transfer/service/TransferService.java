package com.example.digitalbank.transfer.service;

import com.example.digitalbank.account.entity.Account;
import com.example.digitalbank.account.repository.AccountRepository;
import com.example.digitalbank.exception.AccountNotFoundException;
import com.example.digitalbank.exception.InsufficientBalanceException;
import com.example.digitalbank.exception.InvalidTransferException;
import com.example.digitalbank.exception.TransferNotFoundException;
import com.example.digitalbank.notification.event.TransferCompletedEvent;
import com.example.digitalbank.transaction.entity.Transaction;
import com.example.digitalbank.transaction.entity.TransactionType;
import com.example.digitalbank.transaction.repository.TransactionRepository;
import com.example.digitalbank.transfer.dto.TransferRequest;
import com.example.digitalbank.transfer.dto.TransferResponse;
import com.example.digitalbank.transfer.entity.Transfer;
import com.example.digitalbank.transfer.entity.TransferStatus;
import com.example.digitalbank.transfer.repository.TransferRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;
    private final TransactionRepository transactionRepository;
    private final ApplicationEventPublisher eventPublisher;

    public TransferService(AccountRepository accountRepository,
                           TransferRepository transferRepository,
                           TransactionRepository transactionRepository,
                           ApplicationEventPublisher eventPublisher) {
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
        this.transactionRepository = transactionRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public TransferResponse transfer(TransferRequest request) {
        validateBusinessRules(request);

        List<Long> orderedIds = List.of(request.fromAccountId(), request.toAccountId())
                .stream()
                .sorted(Comparator.naturalOrder())
                .toList();

        List<Account> lockedAccounts = accountRepository.findAllByIdsForUpdate(orderedIds);
        if (lockedAccounts.size() != 2) {
            if (lockedAccounts.stream().noneMatch(account -> account.getId().equals(request.fromAccountId()))) {
                throw new AccountNotFoundException(request.fromAccountId());
            }
            throw new AccountNotFoundException(request.toAccountId());
        }

        Map<Long, Account> accountMap = new HashMap<>();
        lockedAccounts.forEach(account -> accountMap.put(account.getId(), account));

        Account fromAccount = accountMap.get(request.fromAccountId());
        Account toAccount = accountMap.get(request.toAccountId());

        if (fromAccount.getBalance().compareTo(request.amount()) < 0) {
            throw new InsufficientBalanceException(fromAccount.getId());
        }

        fromAccount.debit(request.amount());
        toAccount.credit(request.amount());

        Transfer transfer = transferRepository.save(new Transfer(
                fromAccount,
                toAccount,
                request.amount(),
                TransferStatus.COMPLETED
        ));

        Transaction debit = new Transaction(
                fromAccount,
                transfer,
                TransactionType.DEBIT,
                request.amount(),
                "Transferência enviada para conta " + toAccount.getId()
        );

        Transaction credit = new Transaction(
                toAccount,
                transfer,
                TransactionType.CREDIT,
                request.amount(),
                "Transferência recebida da conta " + fromAccount.getId()
        );

        transactionRepository.saveAll(List.of(debit, credit));

        eventPublisher.publishEvent(new TransferCompletedEvent(
                transfer.getId(),
                fromAccount.getId(),
                toAccount.getId(),
                request.amount()
        ));

        return toResponse(transfer);
    }

    public List<TransferResponse> findAll() {
        return transferRepository.findAll().stream().map(this::toResponse).toList();
    }

    public TransferResponse findById(Long id) {
        Transfer transfer = transferRepository.findById(id)
                .orElseThrow(() -> new TransferNotFoundException(id));
        return toResponse(transfer);
    }

    private void validateBusinessRules(TransferRequest request) {
        if (request.fromAccountId().equals(request.toAccountId())) {
            throw new InvalidTransferException("Conta de origem e destino não podem ser a mesma");
        }
        if (request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransferException("Valor da transferência deve ser maior que zero");
        }
    }

    private TransferResponse toResponse(Transfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getFromAccount().getId(),
                transfer.getToAccount().getId(),
                transfer.getAmount(),
                transfer.getStatus(),
                transfer.getCreatedAt()
        );
    }
}
