package com.myguncash.service;

import com.myguncash.entity.Account;
import com.myguncash.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public List<Account> getRootAccounts() {
        return accountRepository.findByParentIsNull();
    }

    public List<Account> getChildAccounts(Long parentId) {
        return accountRepository.findByParentId(parentId);
    }

    public Account getAccountById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }

    public Account getAccountByCode(String code) {
        return accountRepository.findByCode(code);
    }

    @Transactional
    public Account createAccount(Account account) {
        if (account.getCode() != null && accountRepository.findByCode(account.getCode()) != null) {
            throw new RuntimeException("Account code already exists");
        }
        return accountRepository.save(account);
    }

    @Transactional
    public Account updateAccount(Long id, Account account) {
        Account existing = getAccountById(id);
        existing.setCode(account.getCode());
        existing.setName(account.getName());
        existing.setType(account.getType());
        existing.setParent(account.getParent());
        existing.setIsActive(account.getIsActive());
        return accountRepository.save(existing);
    }

    @Transactional
    public void deleteAccount(Long id) {
        accountRepository.deleteById(id);
    }
}

