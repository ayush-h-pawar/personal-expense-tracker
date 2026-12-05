package com.ayush.expense.service;

import com.ayush.expense.dto.Forms;
import com.ayush.expense.entity.*;
import com.ayush.expense.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
  private final AccountRepository accounts;
  private final CategoryRepository categories;
  private final PasswordEncoder encoder;
  private final CurrencyService currencies;

  public AccountService(
      AccountRepository a, CategoryRepository c, PasswordEncoder e, CurrencyService s) {
    accounts = a;
    categories = c;
    encoder = e;
    currencies = s;
  }

  public Account current(String email) {
    return accounts
        .findByEmail(email)
        .orElseThrow(() -> new IllegalArgumentException("Account not found."));
  }

  @Transactional
  public Account register(Forms.Register f) {
    String email = f.email.trim().toLowerCase(java.util.Locale.ROOT);
    if (accounts.findByEmail(email).isPresent())
      throw new IllegalArgumentException("An account with that email already exists.");
    Account a = new Account();
    a.setEmail(email);
    a.setName(f.name.trim());
    a.setPassword(encoder.encode(f.password));
    a.setCurrency(currencies.validate(f.currency));
    accounts.save(a);
    for (String n :
        new String[] {
          "Food & Dining",
          "Shopping",
          "Transport",
          "Bills & Utilities",
          "Entertainment",
          "Health",
          "Salary",
          "Freelance",
          "Other"
        }) {
      Category c = new Category();
      c.setUserId(a.getId());
      c.setName(n);
      categories.save(c);
    }
    return a;
  }

  @Transactional
  public void profile(Account a, String name, String currency) {
    if (a.getDemo())
      throw new IllegalArgumentException(
          "Demo profile is protected. Create your own account to personalize it.");
    if (name == null || name.isBlank() || name.length() > 80)
      throw new IllegalArgumentException("Name must contain 1–80 characters.");
    a.setName(name.trim());
    a.setCurrency(currencies.validate(currency));
    accounts.save(a);
  }

  @Transactional
  public void password(Account a, String old, String next, String confirm) {
    if (a.getDemo()) throw new IllegalArgumentException("The demo password cannot be changed.");
    if (!encoder.matches(old, a.getPassword()))
      throw new IllegalArgumentException("Current password is incorrect.");
    if (next.length() < 8 || next.length() > 72 || !next.equals(confirm))
      throw new IllegalArgumentException("Passwords must match and contain 8–72 characters.");
    a.setPassword(encoder.encode(next));
    accounts.save(a);
  }
}
