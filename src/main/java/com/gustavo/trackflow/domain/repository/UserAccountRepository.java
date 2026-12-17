package com.gustavo.trackflow.domain.repository;

import com.gustavo.trackflow.domain.entities.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
}
