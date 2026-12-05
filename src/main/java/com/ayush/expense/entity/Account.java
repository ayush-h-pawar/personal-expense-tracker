package com.ayush.expense.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "accounts")
public class Account {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  public Long getId() {
    return id;
  }

  public void setId(Long value) {
    this.id = value;
  }

  @Column(nullable = false, length = 80)
  private String name;

  public String getName() {
    return name;
  }

  public void setName(String value) {
    this.name = value;
  }

  @Column(nullable = false, unique = true, length = 160)
  private String email;

  public String getEmail() {
    return email;
  }

  public void setEmail(String value) {
    this.email = value;
  }

  @Column(nullable = false)
  private String password;

  public String getPassword() {
    return password;
  }

  public void setPassword(String value) {
    this.password = value;
  }

  @Column(nullable = false, length = 3)
  private String currency;

  public String getCurrency() {
    return currency;
  }

  public void setCurrency(String value) {
    this.currency = value;
  }

  private boolean demo;

  public boolean getDemo() {
    return demo;
  }

  public void setDemo(boolean value) {
    this.demo = value;
  }
}
