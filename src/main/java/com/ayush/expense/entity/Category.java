package com.ayush.expense.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "categories", uniqueConstraints = @UniqueConstraint(columnNames = {"userId", "name"}))
public class Category {
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(
      name = "userId",
      insertable = false,
      updatable = false,
      foreignKey = @ForeignKey(name = "fk_category_account"))
  private Account owner;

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

  @Column(nullable = false, length = 60)
  private String name;

  public String getName() {
    return name;
  }

  public void setName(String value) {
    this.name = value;
  }
}
