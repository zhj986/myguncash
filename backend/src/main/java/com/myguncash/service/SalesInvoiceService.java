package com.myguncash.service;

import com.myguncash.entity.SalesInvoice;
import com.myguncash.entity.SalesInvoiceItem;
import com.myguncash.repository.SalesInvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SalesInvoiceService {
    private final SalesInvoiceRepository salesInvoiceRepository;

    public List<SalesInvoice> getAllSalesInvoices() {
        return salesInvoiceRepository.findAll();
    }

    public SalesInvoice getSalesInvoiceById(Long id) {
        return salesInvoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sales invoice not found"));
    }

    @Transactional
    public SalesInvoice createSalesInvoice(SalesInvoice salesInvoice) {
        // 计算总金额
        calculateTotalAmount(salesInvoice);
        
        // 设置发票项中的salesInvoice引用
        if (salesInvoice.getItems() != null) {
            for (SalesInvoiceItem item : salesInvoice.getItems()) {
                item.setSalesInvoice(salesInvoice);
            }
        }
        
        return salesInvoiceRepository.save(salesInvoice);
    }

    @Transactional
    public SalesInvoice updateSalesInvoice(Long id, SalesInvoice salesInvoice) {
        SalesInvoice existing = getSalesInvoiceById(id);
        existing.setCustomer(salesInvoice.getCustomer());
        existing.setInvoiceDate(salesInvoice.getInvoiceDate());
        existing.setItems(salesInvoice.getItems());
        existing.setJob(salesInvoice.getJob());
        
        calculateTotalAmount(existing);
        
        // 更新发票项中的salesInvoice引用
        if (existing.getItems() != null) {
            for (SalesInvoiceItem item : existing.getItems()) {
                item.setSalesInvoice(existing);
            }
        }
        
        return salesInvoiceRepository.save(existing);
    }

    @Transactional
    public SalesInvoice updateSalesInvoiceStatus(Long id, SalesInvoice.InvoiceStatus status) {
        SalesInvoice invoice = getSalesInvoiceById(id);
        invoice.setStatus(status);
        return salesInvoiceRepository.save(invoice);
    }

    @Transactional
    public void deleteSalesInvoice(Long id) {
        salesInvoiceRepository.deleteById(id);
    }

    private void calculateTotalAmount(SalesInvoice salesInvoice) {
        if (salesInvoice.getItems() != null && !salesInvoice.getItems().isEmpty()) {
            BigDecimal total = salesInvoice.getItems().stream()
                    .map(item -> {
                        BigDecimal amount = item.getQuantity().multiply(item.getUnitPrice());
                        item.setAmount(amount);
                        return amount;
                    })
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            salesInvoice.setTotalAmount(total);
        } else {
            salesInvoice.setTotalAmount(BigDecimal.ZERO);
        }
    }
}

