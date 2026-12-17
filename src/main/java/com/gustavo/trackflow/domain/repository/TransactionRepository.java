package com.gustavo.trackflow.domain.repository;

import com.gustavo.trackflow.domain.entities.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
}
