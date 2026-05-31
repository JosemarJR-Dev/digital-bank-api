package com.example.digitalbank.notification.service;

import com.example.digitalbank.account.entity.Account;
import com.example.digitalbank.account.repository.AccountRepository;
import com.example.digitalbank.notification.entity.Notification;
import com.example.digitalbank.notification.entity.NotificationStatus;
import com.example.digitalbank.notification.event.TransferCompletedEvent;
import com.example.digitalbank.notification.repository.NotificationRepository;
import com.example.digitalbank.transfer.entity.Transfer;
import com.example.digitalbank.transfer.repository.TransferRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Optional;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationRepository notificationRepository;
    private final TransferRepository transferRepository;
    private final AccountRepository accountRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository,
                                   TransferRepository transferRepository,
                                   AccountRepository accountRepository) {
        this.notificationRepository = notificationRepository;
        this.transferRepository = transferRepository;
        this.accountRepository = accountRepository;
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onTransferCompleted(TransferCompletedEvent event) {
        Optional<Transfer> transferOpt = transferRepository.findById(event.transferId());
        Optional<Account> fromAccountOpt = accountRepository.findById(event.fromAccountId());
        Optional<Account> toAccountOpt = accountRepository.findById(event.toAccountId());

        if (transferOpt.isEmpty() || fromAccountOpt.isEmpty() || toAccountOpt.isEmpty()) {
            LOGGER.warn("Evento de transferência {} ignorado por dados não encontrados", event.transferId());
            return;
        }

        Transfer transfer = transferOpt.get();
        notifyTransferCompleted(fromAccountOpt.get(), transfer);
        notifyTransferCompleted(toAccountOpt.get(), transfer);
    }

    @Override
    public void notifyTransferCompleted(Account account, Transfer transfer) {
        boolean sender = transfer.getFromAccount().getId().equals(account.getId());
        String message = sender
                ? "Transferência enviada para conta %d no valor de %s".formatted(
                transfer.getToAccount().getId(), transfer.getAmount())
                : "Transferência recebida da conta %d no valor de %s".formatted(
                transfer.getFromAccount().getId(), transfer.getAmount());

        Notification notification = new Notification(account, transfer, message, NotificationStatus.SENT);
        notificationRepository.save(notification);

        LOGGER.info("Notificação salva para conta {} na transferência {}", account.getId(), transfer.getId());
    }
}
