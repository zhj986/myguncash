package com.myguncash.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "purchase_orders")
@Data
public class PurchaseOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String orderNumber; // 订单号

    @ManyToOne
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(nullable = false)
    private LocalDate orderDate; // 订单日期

    @Column(precision = 19, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO; // 总金额

    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.PENDING; // 状态

    @ManyToOne
    @JoinColumn(name = "job_id")
    private Job job; // 项目（可选）

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL)
    private List<PurchaseOrderItem> items;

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

    public enum OrderStatus {
        PENDING,    // 待处理
        RECEIVED,   // 已收货
        PAID,       // 已付款
        CANCELLED   // 已取消
    }
}

