package com.ayush.expense.repository;

import com.ayush.expense.entity.Entry;

public interface EntryRepository
    extends org.springframework.data.jpa.repository.JpaRepository<Entry, Long>,
        org.springframework.data.jpa.repository.JpaSpecificationExecutor<Entry> {
  java.util.List<Entry> findByUserIdOrderByDateDescIdDesc(Long userId);

  java.util.Optional<Entry> findByIdAndUserId(Long id, Long userId);
}
