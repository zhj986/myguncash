package com.myguncash.service;

import com.myguncash.entity.Expense;
import com.myguncash.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseService {
    private final ExpenseRepository expenseRepository;

    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    public Expense getExpenseById(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
    }

    @Transactional
    public Expense createExpense(Expense expense) {
        return expenseRepository.save(expense);
    }

    @Transactional
    public Expense updateExpense(Long id, Expense expense) {
        Expense existing = getExpenseById(id);
        existing.setEmployee(expense.getEmployee());
        existing.setAccount(expense.getAccount());
        existing.setExpenseDate(expense.getExpenseDate());
        existing.setAmount(expense.getAmount());
        existing.setDescription(expense.getDescription());
        existing.setStatus(expense.getStatus());
        return expenseRepository.save(existing);
    }

    @Transactional
    public Expense updateExpenseStatus(Long id, Expense.ExpenseStatus status) {
        Expense expense = getExpenseById(id);
        expense.setStatus(status);
        return expenseRepository.save(expense);
    }

    @Transactional
    public void deleteExpense(Long id) {
        expenseRepository.deleteById(id);
    }
}

