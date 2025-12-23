package com.myguncash.repository;

import com.myguncash.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    List<Account> findByParentIsNull();
    List<Account> findByParentId(Long parentId);
    Account findByCode(String code);
}

