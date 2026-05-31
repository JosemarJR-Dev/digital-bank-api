package com.example.digitalbank.notification.service;

import com.example.digitalbank.account.entity.Account;
import com.example.digitalbank.transfer.entity.Transfer;

public interface NotificationService {
    void notifyTransferCompleted(Account account, Transfer transfer);
}
