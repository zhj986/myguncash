package com.myguncash.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Table(name = "purchase_order_items")
@Data
public class PurchaseOrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "purchase_order_id", nullable = false)
    @JsonIgnore
    private PurchaseOrder purchaseOrder;

    private String description; // 商品描述

    @Column(precision = 10, scale = 2)
    private BigDecimal quantity = BigDecimal.ONE; // 数量

    @Column(precision = 19, scale = 2)
    private BigDecimal unitPrice = BigDecimal.ZERO; // 单价

    @Column(precision = 19, scale = 2)
    private BigDecimal amount = BigDecimal.ZERO; // 金额

    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account; // 费用科目
}

