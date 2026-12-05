package com.ayush.expense.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Forms {
  public static class Register {
    @NotBlank
    @Size(max = 80)
    public String name;

    @NotBlank
    @Email
    @Size(max = 160)
    public String email;

    @NotBlank
    @Size(min = 8, max = 72)
    public String password;

    @NotBlank public String currency = "INR";

    public String getName() {
      return name;
    }

    public void setName(String x) {
      name = x;
    }

    public String getEmail() {
      return email;
    }

    public void setEmail(String x) {
      email = x;
    }

    public String getPassword() {
      return password;
    }

    public void setPassword(String x) {
      password = x;
    }

    public String getCurrency() {
      return currency;
    }

    public void setCurrency(String x) {
      currency = x;
    }
  }

  public static class Transaction {
    public Long id;

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 13, fraction = 2)
    public BigDecimal amount;

    @NotNull public Long categoryId;

    @NotBlank
    @Pattern(regexp = "INCOME|EXPENSE")
    public String type = "EXPENSE";

    @NotNull @PastOrPresent
    @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
    public LocalDate date = LocalDate.now(java.time.ZoneId.of("Asia/Kolkata"));

    @NotBlank
    @Pattern(regexp = "UPI|CASH|CARD|BANK|OTHER")
    public String paymentMethod = "UPI";

    @Size(max = 500)
    public String notes = "";

    public Long getId() {
      return id;
    }

    public void setId(Long x) {
      id = x;
    }

    public BigDecimal getAmount() {
      return amount;
    }

    public void setAmount(BigDecimal x) {
      amount = x;
    }

    public Long getCategoryId() {
      return categoryId;
    }

    public void setCategoryId(Long x) {
      categoryId = x;
    }

    public String getType() {
      return type;
    }

    public void setType(String x) {
      type = x;
    }

    public LocalDate getDate() {
      return date;
    }

    public void setDate(LocalDate x) {
      date = x;
    }

    public String getPaymentMethod() {
      return paymentMethod;
    }

    public void setPaymentMethod(String x) {
      paymentMethod = x;
    }

    public String getNotes() {
      return notes;
    }

    public void setNotes(String x) {
      notes = x;
    }
  }

  public static class BudgetForm {
    @NotBlank
    @Pattern(regexp = "[0-9]{4}-(0[1-9]|1[0-2])")
    public String month = java.time.YearMonth.now().toString();

    public Long categoryId;

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 13, fraction = 2)
    public BigDecimal amount;

    public String getMonth() {
      return month;
    }

    public void setMonth(String x) {
      month = x;
    }

    public Long getCategoryId() {
      return categoryId;
    }

    public void setCategoryId(Long x) {
      categoryId = x;
    }

    public BigDecimal getAmount() {
      return amount;
    }

    public void setAmount(BigDecimal x) {
      amount = x;
    }
  }
}
