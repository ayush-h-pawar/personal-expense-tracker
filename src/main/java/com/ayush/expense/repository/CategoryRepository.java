package com.ayush.expense.repository;

import com.ayush.expense.entity.Category;

public interface CategoryRepository
    extends org.springframework.data.jpa.repository.JpaRepository<Category, Long> {
  java.util.List<Category> findByUserIdOrderByName(Long userId);

  java.util.Optional<Category> findByIdAndUserId(Long id, Long userId);

  boolean existsByUserIdAndNameIgnoreCase(Long userId, String name);
}
