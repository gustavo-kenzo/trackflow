package com.gustavo.trackflow.domain.entities;

import com.gustavo.trackflow.domain.Auditable;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "bank_accounts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BankAccount extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccount user;

    @Column(name = "bank_name", nullable = false, length = 60)
    private String bankName;

    private String description;

    public BankAccount(UserAccount user, String bankName, String description) {
        this.user = user;
        this.bankName = bankName;
        this.description = description;
    }

    public void updateDescription(String description) {
        this.description = description;
    }

    public void removeDescription() {
        this.description = null;
    }

    public void updateBankName(String bankName) {
        this.bankName = bankName;

    }
}
