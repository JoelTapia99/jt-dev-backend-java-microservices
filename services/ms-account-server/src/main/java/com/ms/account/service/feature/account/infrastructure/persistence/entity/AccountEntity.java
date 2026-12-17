package com.ms.account.service.feature.account.infrastructure.persistence.entity;

import com.ms.account.service.feature.account.domain.enums.AccountType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "accounts",
        indexes = {
                @Index(
                        name = "idx_accounts_customer_id",
                        columnList = "customer_id"
                )
        }
)
public class AccountEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(
            name = "customer_id",
            nullable = false,
            updatable = false
    )
    private UUID customerId;

    @Column(
            name = "account_number",
            nullable = false,
            unique = true,
            updatable = false,
            length = 20
    )
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "account_type",
            nullable = false,
            length = 20
    )
    private AccountType accountType;

    @Column(
            name = "initial_balance",
            nullable = false,
            updatable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal initialBalance;

    @Column(
            name = "available_balance",
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal availableBalance;

    @Column(nullable = false)
    private boolean active;

    @Version
    @Column(nullable = false)
    private Long version;
}