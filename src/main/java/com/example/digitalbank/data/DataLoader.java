package com.example.digitalbank.data;

import com.example.digitalbank.account.entity.Account;
import com.example.digitalbank.account.repository.AccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private final AccountRepository accountRepository;

    public DataLoader(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public void run(String... args) {
        if (accountRepository.count() > 0) {
            return;
        }

        accountRepository.saveAll(List.of(
                new Account("Ana Souza", new BigDecimal("1000.00")),
                new Account("Bruno Lima", new BigDecimal("500.00")),
                new Account("Carla Mendes", new BigDecimal("2500.00"))
        ));
    }
}
