package com.ms.account.service.feature.transaction.infrastructure.persistence.entity;

import com.ms.account.service.feature.account.infrastructure.persistence.entity.AccountEntity;
import com.ms.account.service.feature.transaction.domain.enums.TransactionType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "transactions",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_transactions_account_sequence",
                        columnNames = {"account_id", "sequence_number"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_transactions_account_date",
                        columnList = "account_id, transaction_date"
                )
        }
)
public class TransactionEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(
            name = "account_id",
            nullable = false,
            updatable = false
    )
    private UUID accountId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "account_id",
            insertable = false,
            updatable = false,
            foreignKey = @ForeignKey(
                    name = "fk_transactions_account"
            )
    )
    private AccountEntity account;

    @Column(
            name = "transaction_date",
            nullable = false,
            updatable = false
    )
    private Instant date;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "transaction_type",
            nullable = false,
            length = 20
    )
    private TransactionType transactionType;

    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal amount;

    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal balance;

    @Column(
            name = "sequence_number",
            nullable = false,
            updatable = false
    )
    private long sequence;
}