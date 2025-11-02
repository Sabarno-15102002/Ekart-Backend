package com.sabarno.ekart.entity;

import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class SellerReport {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @OneToOne
    private Seller seller;

    private double totalEarnings = 0;

    private Long totalSells = 0L;

    private double totalRefunds = 0;

    private double totalTax = 0;

    private double netEarnings = 0;

    private Long totalOrders = 0L;

    private Long cancelledOrders = 0L;

    private double totalTransactions = 0;
}
