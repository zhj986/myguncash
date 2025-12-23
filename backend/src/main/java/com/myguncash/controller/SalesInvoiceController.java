package com.myguncash.controller;

import com.myguncash.entity.SalesInvoice;
import com.myguncash.service.SalesInvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sales-invoices")
@RequiredArgsConstructor
public class SalesInvoiceController {
    private final SalesInvoiceService salesInvoiceService;

    @GetMapping
    public ResponseEntity<List<SalesInvoice>> getAllSalesInvoices() {
        return ResponseEntity.ok(salesInvoiceService.getAllSalesInvoices());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SalesInvoice> getSalesInvoiceById(@PathVariable Long id) {
        return ResponseEntity.ok(salesInvoiceService.getSalesInvoiceById(id));
    }

    @PostMapping
    public ResponseEntity<SalesInvoice> createSalesInvoice(@RequestBody SalesInvoice salesInvoice) {
        return ResponseEntity.ok(salesInvoiceService.createSalesInvoice(salesInvoice));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SalesInvoice> updateSalesInvoice(@PathVariable Long id, @RequestBody SalesInvoice salesInvoice) {
        return ResponseEntity.ok(salesInvoiceService.updateSalesInvoice(id, salesInvoice));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<SalesInvoice> updateSalesInvoiceStatus(
            @PathVariable Long id,
            @RequestParam SalesInvoice.InvoiceStatus status) {
        return ResponseEntity.ok(salesInvoiceService.updateSalesInvoiceStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSalesInvoice(@PathVariable Long id) {
        salesInvoiceService.deleteSalesInvoice(id);
        return ResponseEntity.ok().build();
    }
}

