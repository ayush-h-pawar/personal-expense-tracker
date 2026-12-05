package com.ayush.expense.service;

import com.ayush.expense.dto.Forms;
import com.ayush.expense.entity.*;
import com.ayush.expense.repository.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LedgerService {
  private final EntryRepository entries;
  private final CategoryRepository categories;
  private final BudgetRepository budgets;

  public LedgerService(EntryRepository e, CategoryRepository c, BudgetRepository b) {
    entries = e;
    categories = c;
    budgets = b;
  }

  public List<Category> categories(Long u) {
    return categories.findByUserIdOrderByName(u);
  }

  public Category category(Long id, Long u) {
    return categories
        .findByIdAndUserId(id, u)
        .orElseThrow(() -> new IllegalArgumentException("Category not found."));
  }

  public void addCategory(Long u, String name) {
    if (name == null || name.isBlank() || name.trim().length() > 60)
      throw new IllegalArgumentException("Category name must contain 1–60 characters.");
    if (categories.existsByUserIdAndNameIgnoreCase(u, name.trim()))
      throw new IllegalArgumentException("That category already exists.");
    Category c = new Category();
    c.setUserId(u);
    c.setName(name.trim());
    categories.save(c);
  }

  public Entry entry(Long id, Long u) {
    return entries
        .findByIdAndUserId(id, u)
        .orElseThrow(() -> new IllegalArgumentException("Transaction not found."));
  }

  public void save(Long u, Forms.Transaction f) {
    category(f.categoryId, u);
    Entry e = f.id == null ? new Entry() : entry(f.id, u);
    e.setUserId(u);
    e.setCategoryId(f.categoryId);
    e.setAmount(f.amount);
    e.setDate(f.date);
    e.setType(f.type);
    e.setPaymentMethod(f.paymentMethod);
    e.setNotes(f.notes);
    entries.save(e);
  }

  public void delete(Long u, Long id) {
    entries.delete(entry(id, u));
  }

  public List<Entry> all(Long u) {
    return entries.findByUserIdOrderByDateDescIdDesc(u);
  }

  public List<Entry> filter(
      Long u,
      String q,
      String type,
      Long cat,
      LocalDate from,
      LocalDate to,
      String payment,
      String sort) {
    return entries.findAll(spec(u, q, type, cat, from, to, payment), order(sort));
  }

  public org.springframework.data.domain.Page<Entry> page(
      Long u,
      String q,
      String type,
      Long cat,
      LocalDate from,
      LocalDate to,
      String payment,
      String sort,
      int page) {
    return entries.findAll(
        spec(u, q, type, cat, from, to, payment),
        org.springframework.data.domain.PageRequest.of(Math.max(0, page), 10, order(sort)));
  }

  private org.springframework.data.domain.Sort order(String sort) {
    return switch (sort == null ? "" : sort) {
      case "oldest" -> org.springframework.data.domain.Sort.by("date", "id").ascending();
      case "amount" -> org.springframework.data.domain.Sort.by("amount", "id").descending();
      default -> org.springframework.data.domain.Sort.by("date", "id").descending();
    };
  }

  private org.springframework.data.jpa.domain.Specification<Entry> spec(
      Long u, String q, String type, Long cat, LocalDate from, LocalDate to, String payment) {
    if (from != null && to != null && from.isAfter(to))
      throw new IllegalArgumentException("Start date must be on or before end date.");
    return (root, query, cb) -> {
      var predicates = new ArrayList<jakarta.persistence.criteria.Predicate>();
      // Ownership is mandatory, regardless of the optional filter values.
      predicates.add(cb.equal(root.get("userId"), u));
      if (type != null && !type.isBlank()) predicates.add(cb.equal(root.get("type"), type));
      if (cat != null) predicates.add(cb.equal(root.get("categoryId"), cat));
      if (from != null) predicates.add(cb.greaterThanOrEqualTo(root.get("date"), from));
      if (to != null) predicates.add(cb.lessThanOrEqualTo(root.get("date"), to));
      if (payment != null && !payment.isBlank())
        predicates.add(cb.equal(root.get("paymentMethod"), payment));
      if (q != null && !q.isBlank()) {
        String term =
            "%"
                + q.toLowerCase(Locale.ROOT)
                    .replace("!", "!!")
                    .replace("%", "!%")
                    .replace("_", "!_")
                + "%";
        predicates.add(
            cb.or(
                cb.like(cb.lower(root.get("notes")), term, '!'),
                cb.like(cb.lower(root.join("category").get("name")), term, '!')));
      }
      return cb.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
    };
  }

  public BigDecimal sum(List<Entry> list, String type) {
    return list.stream()
        .filter(e -> type.equals(e.getType()))
        .map(Entry::getAmount)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  public List<Budget> budgets(Long u) {
    return budgets.findByUserIdOrderByMonthDesc(u);
  }

  public void budget(Long u, Forms.BudgetForm f) {
    if (f.categoryId != null) category(f.categoryId, u);
    Budget b =
        budgets(u).stream()
            .filter(
                x ->
                    x.getMonth().equals(f.month) && Objects.equals(x.getCategoryId(), f.categoryId))
            .findFirst()
            .orElseGet(Budget::new);
    b.setUserId(u);
    b.setCategoryId(f.categoryId);
    b.setMonth(f.month);
    b.setAmount(f.amount);
    budgets.save(b);
  }

  public void deleteBudget(Long u, Long id) {
    budgets.delete(
        budgets
            .findByIdAndUserId(id, u)
            .orElseThrow(() -> new IllegalArgumentException("Budget not found.")));
  }

  public BigDecimal spent(Long u, Budget b) {
    return sum(
        all(u).stream()
            .filter(
                e ->
                    YearMonth.from(e.getDate()).toString().equals(b.getMonth())
                        && (b.getCategoryId() == null
                            || b.getCategoryId().equals(e.getCategoryId())))
            .toList(),
        "EXPENSE");
  }

  public static String csvCell(String value) {
    String s = value == null ? "" : value;
    if ((!s.stripLeading().isEmpty() && "=+@-".indexOf(s.stripLeading().charAt(0)) >= 0))
      s = "'" + s;
    return "\"" + s.replace("\"", "\"\"") + "\"";
  }
}
