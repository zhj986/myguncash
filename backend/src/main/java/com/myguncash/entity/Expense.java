package com.myguncash.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "expenses")
@Data
public class Expense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String expenseNumber; // 费用单号

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    private Account account; // 费用科目

    @Column(nullable = false)
    private LocalDate expenseDate; // 费用日期

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount; // 金额

    private String description; // 描述

    @Enumerated(EnumType.STRING)
    private ExpenseStatus status = ExpenseStatus.PENDING; // 状态

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum ExpenseStatus {
        PENDING,    // 待审批
        APPROVED,   // 已批准
        PAID,       // 已支付
        REJECTED    // 已拒绝
    }
}

