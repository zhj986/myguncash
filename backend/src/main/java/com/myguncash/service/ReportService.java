package com.myguncash.service;

import com.myguncash.entity.Account;
import com.myguncash.entity.JournalEntry;
import com.myguncash.entity.JournalEntryLine;
import com.myguncash.repository.AccountRepository;
import com.myguncash.repository.JournalEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final JournalEntryRepository journalEntryRepository;
    private final AccountRepository accountRepository;

    public Map<String, Object> generateBalanceSheet(LocalDate date) {
        List<JournalEntry> entries = journalEntryRepository.findByEntryDateBetween(
                LocalDate.of(1900, 1, 1), date);
        
        Map<Long, BigDecimal> accountBalances = calculateAccountBalances(entries);
        
        List<Account> assets = accountRepository.findAll().stream()
                .filter(a -> a.getType() == Account.AccountType.ASSET)
                .collect(Collectors.toList());
        
        List<Account> liabilities = accountRepository.findAll().stream()
                .filter(a -> a.getType() == Account.AccountType.LIABILITY)
                .collect(Collectors.toList());
        
        List<Account> equity = accountRepository.findAll().stream()
                .filter(a -> a.getType() == Account.AccountType.EQUITY)
                .collect(Collectors.toList());
        
        BigDecimal totalAssets = assets.stream()
                .map(a -> accountBalances.getOrDefault(a.getId(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalLiabilities = liabilities.stream()
                .map(a -> accountBalances.getOrDefault(a.getId(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalEquity = equity.stream()
                .map(a -> accountBalances.getOrDefault(a.getId(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Object> result = new HashMap<>();
        result.put("date", date);
        result.put("assets", formatAccounts(assets, accountBalances));
        result.put("liabilities", formatAccounts(liabilities, accountBalances));
        result.put("equity", formatAccounts(equity, accountBalances));
        result.put("totalAssets", totalAssets);
        result.put("totalLiabilities", totalLiabilities);
        result.put("totalEquity", totalEquity);
        
        return result;
    }

    public Map<String, Object> generateIncomeStatement(LocalDate startDate, LocalDate endDate) {
        List<JournalEntry> entries = journalEntryRepository.findByEntryDateBetween(startDate, endDate);
        Map<Long, BigDecimal> accountBalances = calculateAccountBalances(entries);
        
        List<Account> revenues = accountRepository.findAll().stream()
                .filter(a -> a.getType() == Account.AccountType.REVENUE)
                .collect(Collectors.toList());
        
        List<Account> expenses = accountRepository.findAll().stream()
                .filter(a -> a.getType() == Account.AccountType.EXPENSE)
                .collect(Collectors.toList());
        
        BigDecimal totalRevenue = revenues.stream()
                .map(a -> accountBalances.getOrDefault(a.getId(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalExpenses = expenses.stream()
                .map(a -> accountBalances.getOrDefault(a.getId(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal netIncome = totalRevenue.subtract(totalExpenses);
        
        Map<String, Object> result = new HashMap<>();
        result.put("startDate", startDate);
        result.put("endDate", endDate);
        result.put("revenues", formatAccounts(revenues, accountBalances));
        result.put("expenses", formatAccounts(expenses, accountBalances));
        result.put("totalRevenue", totalRevenue);
        result.put("totalExpenses", totalExpenses);
        result.put("netIncome", netIncome);
        
        return result;
    }

    public Map<String, Object> generateCashFlowStatement(LocalDate startDate, LocalDate endDate) {
        // 简化版现金流量表
        List<JournalEntry> entries = journalEntryRepository.findByEntryDateBetween(startDate, endDate);
        Map<Long, BigDecimal> accountBalances = calculateAccountBalances(entries);
        
        // 查找现金科目
        List<Account> cashAccounts = accountRepository.findAll().stream()
                .filter(a -> a.getType() == Account.AccountType.ASSET && 
                            (a.getName().contains("现金") || a.getName().contains("银行")))
                .collect(Collectors.toList());
        
        BigDecimal cashFlow = cashAccounts.stream()
                .map(a -> accountBalances.getOrDefault(a.getId(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, Object> result = new HashMap<>();
        result.put("startDate", startDate);
        result.put("endDate", endDate);
        result.put("cashFlow", cashFlow);
        result.put("cashAccounts", formatAccounts(cashAccounts, accountBalances));
        
        return result;
    }

    private Map<Long, BigDecimal> calculateAccountBalances(List<JournalEntry> entries) {
        Map<Long, BigDecimal> balances = new HashMap<>();
        
        for (JournalEntry entry : entries) {
            if (entry.getStatus() != JournalEntry.EntryStatus.POSTED) {
                continue;
            }
            
            if (entry.getLines() != null) {
                for (JournalEntryLine line : entry.getLines()) {
                    Long accountId = line.getAccount().getId();
                    BigDecimal debit = line.getDebitAmount();
                    BigDecimal credit = line.getCreditAmount();
                    
                    Account account = line.getAccount();
                    BigDecimal balance = balances.getOrDefault(accountId, BigDecimal.ZERO);
                    
                    // 根据科目类型计算余额
                    if (account.getType() == Account.AccountType.ASSET || 
                        account.getType() == Account.AccountType.EXPENSE) {
                        balance = balance.add(debit).subtract(credit);
                    } else {
                        balance = balance.add(credit).subtract(debit);
                    }
                    
                    balances.put(accountId, balance);
                }
            }
        }
        
        return balances;
    }

    private List<Map<String, Object>> formatAccounts(List<Account> accounts, Map<Long, BigDecimal> balances) {
        return accounts.stream()
                .map(account -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", account.getId());
                    map.put("code", account.getCode());
                    map.put("name", account.getName());
                    map.put("balance", balances.getOrDefault(account.getId(), BigDecimal.ZERO));
                    return map;
                })
                .collect(Collectors.toList());
    }
}

