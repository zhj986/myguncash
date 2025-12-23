package com.myguncash.service;

import com.myguncash.entity.PurchaseOrder;
import com.myguncash.entity.PurchaseOrderItem;
import com.myguncash.repository.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseOrderService {
    private final PurchaseOrderRepository purchaseOrderRepository;

    public List<PurchaseOrder> getAllPurchaseOrders() {
        return purchaseOrderRepository.findAll();
    }

    public PurchaseOrder getPurchaseOrderById(Long id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Purchase order not found"));
    }

    @Transactional
    public PurchaseOrder createPurchaseOrder(PurchaseOrder purchaseOrder) {
        // 计算总金额
        calculateTotalAmount(purchaseOrder);
        
        // 设置订单项中的purchaseOrder引用
        if (purchaseOrder.getItems() != null) {
            for (PurchaseOrderItem item : purchaseOrder.getItems()) {
                item.setPurchaseOrder(purchaseOrder);
            }
        }
        
        return purchaseOrderRepository.save(purchaseOrder);
    }

    @Transactional
    public PurchaseOrder updatePurchaseOrder(Long id, PurchaseOrder purchaseOrder) {
        PurchaseOrder existing = getPurchaseOrderById(id);
        existing.setSupplier(purchaseOrder.getSupplier());
        existing.setOrderDate(purchaseOrder.getOrderDate());
        existing.setItems(purchaseOrder.getItems());
        existing.setJob(purchaseOrder.getJob());
        
        calculateTotalAmount(existing);
        
        // 更新订单项中的purchaseOrder引用
        if (existing.getItems() != null) {
            for (PurchaseOrderItem item : existing.getItems()) {
                item.setPurchaseOrder(existing);
            }
        }
        
        return purchaseOrderRepository.save(existing);
    }

    @Transactional
    public PurchaseOrder updatePurchaseOrderStatus(Long id, PurchaseOrder.OrderStatus status) {
        PurchaseOrder order = getPurchaseOrderById(id);
        order.setStatus(status);
        return purchaseOrderRepository.save(order);
    }

    @Transactional
    public void deletePurchaseOrder(Long id) {
        purchaseOrderRepository.deleteById(id);
    }

    private void calculateTotalAmount(PurchaseOrder purchaseOrder) {
        if (purchaseOrder.getItems() != null && !purchaseOrder.getItems().isEmpty()) {
            BigDecimal total = purchaseOrder.getItems().stream()
                    .map(item -> {
                        BigDecimal amount = item.getQuantity().multiply(item.getUnitPrice());
                        item.setAmount(amount);
                        return amount;
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            purchaseOrder.setTotalAmount(total);
        } else {
            purchaseOrder.setTotalAmount(BigDecimal.ZERO);
        }
    }
}

