package com.gustavo.trackflow.domain.repository;

import com.gustavo.trackflow.domain.entities.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
}
