package com.ayush.expense.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "budgets")
public class Budget {
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "userId",
      insertable = false,
      updatable = false,
      foreignKey = @ForeignKey(name = "fk_budget_account"))
  private Account owner;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "categoryId",
      insertable = false,
      updatable = false,
      foreignKey = @ForeignKey(name = "fk_budget_category"))
  private Category category;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  public Long getId() {
    return id;
  }

  public void setId(Long value) {
    this.id = value;
  }

  @Column(nullable = false)
  private Long userId;

  public Long getUserId() {
    return userId;
  }

  public void setUserId(Long value) {
    this.userId = value;
  }

  private Long categoryId;

  public Long getCategoryId() {
    return categoryId;
  }

  public void setCategoryId(Long value) {
    this.categoryId = value;
  }

  @Column(nullable = false, length = 7)
  private String month;

  public String getMonth() {
    return month;
  }

  public void setMonth(String value) {
    this.month = value;
  }

  @Column(nullable = false, precision = 15, scale = 2)
  private java.math.BigDecimal amount;

  public java.math.BigDecimal getAmount() {
    return amount;
  }

  public void setAmount(java.math.BigDecimal value) {
    this.amount = value;
  }
}
