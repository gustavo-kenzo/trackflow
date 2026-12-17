package com.gustavo.trackflow.domain.entities;

import com.gustavo.trackflow.domain.Auditable;
import com.gustavo.trackflow.domain.TransactionType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transactions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Transaction extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccount user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bank_account_id", nullable = false)
    private BankAccount bankAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false, precision = 11, scale = 2)
    private BigDecimal amount;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    private String description;

    public Transaction(
            UserAccount user,
            BankAccount bankAccount,
            Category category,
            TransactionType type,
            BigDecimal amount,
            LocalDate transactionDate,
            String description) {
        this.user = user;
        this.bankAccount = bankAccount;
        this.category = category;
        this.type = type;
        this.amount = amount;
        this.transactionDate = transactionDate;
        this.description = description;
    }

    public void updateCategory(Category category) {
        this.category = category;
    }

    public void removeCategory() {
        this.category = null;
    }

    public void updateBankAccount(BankAccount bankAccount) {
        this.bankAccount = bankAccount;
    }

    public void updateAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void updateType(TransactionType type) {
        this.type = type;
    }

    public void updateDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public void updateDescription(String description) {
        this.description = description;
    }

    public void removeDescription() {
        this.description = null;
    }
}
