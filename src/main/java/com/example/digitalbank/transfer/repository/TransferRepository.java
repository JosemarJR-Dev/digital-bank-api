package com.example.digitalbank.transfer.repository;

import com.example.digitalbank.transfer.entity.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<Transfer, Long> {
}
