package com.example.digitalbank.transfer.service;

import com.example.digitalbank.account.entity.Account;
import com.example.digitalbank.account.repository.AccountRepository;
import com.example.digitalbank.exception.AccountNotFoundException;
import com.example.digitalbank.exception.InsufficientBalanceException;
import com.example.digitalbank.exception.InvalidTransferException;
import com.example.digitalbank.notification.event.TransferCompletedEvent;
import com.example.digitalbank.transaction.entity.Transaction;
import com.example.digitalbank.transaction.repository.TransactionRepository;
import com.example.digitalbank.transfer.dto.TransferRequest;
import com.example.digitalbank.transfer.dto.TransferResponse;
import com.example.digitalbank.transfer.entity.Transfer;
import com.example.digitalbank.transfer.repository.TransferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransferRepository transferRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private TransferService transferService;

    private Account source;
    private Account target;

    @BeforeEach
    void setUp() {
        source = new Account("Source", new BigDecimal("1000.00"));
        target = new Account("Target", new BigDecimal("500.00"));
        ReflectionTestUtils.setField(source, "id", 1L);
        ReflectionTestUtils.setField(target, "id", 2L);
    }

    @Test
    void shouldTransferSuccessfully() {
        TransferRequest request = new TransferRequest(1L, 2L, new BigDecimal("100.00"));

        when(accountRepository.findAllByIdsForUpdate(List.of(1L, 2L))).thenReturn(List.of(source, target));
        when(transferRepository.save(any(Transfer.class))).thenAnswer(invocation -> {
            Transfer transfer = invocation.getArgument(0);
            ReflectionTestUtils.setField(transfer, "id", 10L);
            return transfer;
        });

        TransferResponse response = transferService.transfer(request);

        assertThat(source.getBalance()).isEqualByComparingTo("900.00");
        assertThat(target.getBalance()).isEqualByComparingTo("600.00");
        assertThat(response.id()).isEqualTo(10L);
        verify(transactionRepository).saveAll(any());

        ArgumentCaptor<TransferCompletedEvent> eventCaptor = ArgumentCaptor.forClass(TransferCompletedEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue().transferId()).isEqualTo(10L);
    }

    @Test
    void shouldFailWhenInsufficientBalance() {
        TransferRequest request = new TransferRequest(1L, 2L, new BigDecimal("2000.00"));

        when(accountRepository.findAllByIdsForUpdate(List.of(1L, 2L))).thenReturn(List.of(source, target));

        assertThatThrownBy(() -> transferService.transfer(request))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessageContaining("Saldo insuficiente");
    }

    @Test
    void shouldFailWhenSourceAccountNotFound() {
        TransferRequest request = new TransferRequest(1L, 2L, new BigDecimal("50.00"));

        when(accountRepository.findAllByIdsForUpdate(List.of(1L, 2L))).thenReturn(List.of(target));

        assertThatThrownBy(() -> transferService.transfer(request))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("id: 1");
    }

    @Test
    void shouldFailWhenTargetAccountNotFound() {
        TransferRequest request = new TransferRequest(1L, 2L, new BigDecimal("50.00"));

        when(accountRepository.findAllByIdsForUpdate(List.of(1L, 2L))).thenReturn(List.of(source));

        assertThatThrownBy(() -> transferService.transfer(request))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("id: 2");
    }

    @Test
    void shouldFailWhenAmountIsInvalid() {
        TransferRequest request = new TransferRequest(1L, 2L, BigDecimal.ZERO);

        assertThatThrownBy(() -> transferService.transfer(request))
                .isInstanceOf(InvalidTransferException.class)
                .hasMessageContaining("maior que zero");
    }

    @Test
    void shouldFailWhenTransferToSameAccount() {
        TransferRequest request = new TransferRequest(1L, 1L, new BigDecimal("10.00"));

        assertThatThrownBy(() -> transferService.transfer(request))
                .isInstanceOf(InvalidTransferException.class)
                .hasMessageContaining("não podem ser a mesma");
    }

    @Test
    void shouldRegisterDebitAndCreditTransactions() {
        TransferRequest request = new TransferRequest(1L, 2L, new BigDecimal("25.00"));

        when(accountRepository.findAllByIdsForUpdate(List.of(1L, 2L))).thenReturn(List.of(source, target));
        when(transferRepository.save(any(Transfer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        transferService.transfer(request);

        ArgumentCaptor<List<Transaction>> transactionsCaptor = ArgumentCaptor.forClass(List.class);
        verify(transactionRepository, times(1)).saveAll(transactionsCaptor.capture());
        List<Transaction> transactions = transactionsCaptor.getValue();

        assertThat(transactions).hasSize(2);
        assertThat(transactions).extracting(Transaction::getType)
                .containsExactlyInAnyOrder(
                        com.example.digitalbank.transaction.entity.TransactionType.DEBIT,
                        com.example.digitalbank.transaction.entity.TransactionType.CREDIT
                );
    }
}
