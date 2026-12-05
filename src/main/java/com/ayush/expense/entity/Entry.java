package com.ayush.expense.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "entries", indexes = @Index(name = "idx_entry_user_date", columnList = "userId,date"))
public class Entry {
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "userId",
      insertable = false,
      updatable = false,
      foreignKey = @ForeignKey(name = "fk_entry_account"))
  private Account owner;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "categoryId",
      insertable = false,
      updatable = false,
      foreignKey = @ForeignKey(name = "fk_entry_category"))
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

  @Column(nullable = false)
  private Long categoryId;

  public Long getCategoryId() {
    return categoryId;
  }

  public void setCategoryId(Long value) {
    this.categoryId = value;
  }

  @Column(nullable = false, precision = 15, scale = 2)
  private java.math.BigDecimal amount;

  public java.math.BigDecimal getAmount() {
    return amount;
  }

  public void setAmount(java.math.BigDecimal value) {
    this.amount = value;
  }

  @Column(nullable = false, length = 10)
  private String type;

  public String getType() {
    return type;
  }

  public void setType(String value) {
    this.type = value;
  }

  @Column(nullable = false)
  private java.time.LocalDate date;

  public java.time.LocalDate getDate() {
    return date;
  }

  public void setDate(java.time.LocalDate value) {
    this.date = value;
  }

  @Column(nullable = false, length = 20)
  private String paymentMethod;

  public String getPaymentMethod() {
    return paymentMethod;
  }

  public void setPaymentMethod(String value) {
    this.paymentMethod = value;
  }

  @Column(length = 500)
  private String notes;

  public String getNotes() {
    return notes;
  }

  public void setNotes(String value) {
    this.notes = value;
  }
}
