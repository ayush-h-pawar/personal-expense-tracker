package com.ayush.expense.repository;

import com.ayush.expense.entity.Budget;

public interface BudgetRepository
    extends org.springframework.data.jpa.repository.JpaRepository<Budget, Long> {
  java.util.List<Budget> findByUserIdOrderByMonthDesc(Long userId);

  java.util.Optional<Budget> findByIdAndUserId(Long id, Long userId);
}
