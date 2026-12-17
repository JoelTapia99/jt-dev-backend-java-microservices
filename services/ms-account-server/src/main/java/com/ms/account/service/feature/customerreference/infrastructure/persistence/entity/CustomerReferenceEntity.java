package com.ms.account.service.feature.customerreference.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "customer_references")
@Getter
@Setter
@NoArgsConstructor
public class CustomerReferenceEntity {

    @Id
    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false)
    private boolean active;
}