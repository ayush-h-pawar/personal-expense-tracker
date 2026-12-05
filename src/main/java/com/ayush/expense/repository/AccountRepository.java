package com.ayush.expense.repository;

import com.ayush.expense.entity.Account;

public interface AccountRepository
    extends org.springframework.data.jpa.repository.JpaRepository<Account, Long> {
  java.util.Optional<Account> findByEmail(String email);
}
