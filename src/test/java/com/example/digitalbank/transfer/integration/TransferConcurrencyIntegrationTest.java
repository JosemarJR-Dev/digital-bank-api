package com.example.digitalbank.transfer.integration;

import com.example.digitalbank.account.entity.Account;
import com.example.digitalbank.account.repository.AccountRepository;
import com.example.digitalbank.exception.InsufficientBalanceException;
import com.example.digitalbank.notification.repository.NotificationRepository;
import com.example.digitalbank.transaction.repository.TransactionRepository;
import com.example.digitalbank.transfer.dto.TransferRequest;
import com.example.digitalbank.transfer.repository.TransferRepository;
import com.example.digitalbank.transfer.service.TransferService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class TransferConcurrencyIntegrationTest {

    @Autowired
    private TransferService transferService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransferRepository transferRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    private Long sourceId;
    private Long targetId;

    @BeforeEach
    void setup() {
        notificationRepository.deleteAll();
        transactionRepository.deleteAll();
        transferRepository.deleteAll();
        accountRepository.deleteAll();

        Account source = accountRepository.save(new Account("Conta Origem", new BigDecimal("1000.00")));
        Account target = accountRepository.save(new Account("Conta Destino", new BigDecimal("0.00")));

        sourceId = source.getId();
        targetId = target.getId();
    }

    @Test
    void shouldKeepConsistencyWhenTransfersRunConcurrently() throws Exception {
        int threads = 20;
        BigDecimal amount = new BigDecimal("100.00");

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<>();

        for (int i = 0; i < threads; i++) {
            Callable<Boolean> task = () -> {
                startLatch.await();
                try {
                    transferService.transfer(new TransferRequest(sourceId, targetId, amount));
                    return true;
                } catch (InsufficientBalanceException e) {
                    return false;
                }
            };
            futures.add(executor.submit(task));
        }

        startLatch.countDown();

        int successes = 0;
        for (Future<Boolean> future : futures) {
            if (future.get()) {
                successes++;
            }
        }

        executor.shutdown();

        Account updatedSource = accountRepository.findById(sourceId).orElseThrow();
        Account updatedTarget = accountRepository.findById(targetId).orElseThrow();

        assertThat(successes).isLessThanOrEqualTo(10);
        assertThat(updatedSource.getBalance()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
        assertThat(updatedSource.getBalance())
                .isEqualByComparingTo(new BigDecimal("1000.00").subtract(amount.multiply(BigDecimal.valueOf(successes))));
        assertThat(updatedTarget.getBalance())
                .isEqualByComparingTo(amount.multiply(BigDecimal.valueOf(successes)));

        assertThat(transferRepository.count()).isEqualTo(successes);
        assertThat(transactionRepository.count()).isEqualTo(successes * 2L);
    }
}
