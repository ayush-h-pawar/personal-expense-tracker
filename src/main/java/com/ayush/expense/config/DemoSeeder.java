package com.ayush.expense.config;

import com.ayush.expense.dto.Forms;
import com.ayush.expense.entity.*;
import com.ayush.expense.repository.*;
import com.ayush.expense.service.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DemoSeeder implements CommandLineRunner {
  private final boolean enabled;
  private final AccountService accounts;
  private final AccountRepository repo;
  private final LedgerService ledger;

  public DemoSeeder(
      @Value("${app.demo-enabled}") boolean e,
      AccountService a,
      AccountRepository r,
      LedgerService l) {
    enabled = e;
    accounts = a;
    repo = r;
    ledger = l;
  }

  @Override
  @Transactional
  public void run(String... args) {
    if (!enabled || repo.findByEmail("demo@expense.local").isPresent()) return;
    Forms.Register f = new Forms.Register();
    f.name = "Alex Morgan";
    f.email = "demo@expense.local";
    f.password = "Demo@12345";
    f.currency = "INR";
    Account a = accounts.register(f);
    a.setDemo(true);
    repo.save(a);
    Map<String, Long> ids = new HashMap<>();
    ledger.categories(a.getId()).forEach(c -> ids.put(c.getName(), c.getId()));
    Random rng = new Random(42);
    LocalDate today = LocalDate.now();
    for (int i = 5; i >= 0; i--) {
      YearMonth month = YearMonth.now().minusMonths(i);
      entry(
          a,
          ids.get("Salary"),
          "INCOME",
          68000 + i * 1200,
          month.atDay(1),
          "BANK",
          "Monthly salary");
      entry(
          a,
          ids.get("Freelance"),
          "INCOME",
          9000 + rng.nextInt(6000),
          month.atDay(Math.min(today.getDayOfMonth(), 3)),
          "BANK",
          "Design collaboration");
      String[] names = {
        "Food & Dining", "Shopping", "Transport", "Bills & Utilities", "Entertainment", "Health"
      };
      int[] base = {4200, 6800, 2300, 12500, 1800, 1200};
      for (int n = 0; n < names.length; n++) {
        for (int k = 0; k < 3; k++) {
          int day = 2 + k * 9 + n;
          LocalDate date = month.atDay(Math.min(day, month.lengthOfMonth()));
          if (date.isAfter(today)) date = today;
          entry(
              a,
              ids.get(names[n]),
              "EXPENSE",
              base[n] / 3 + rng.nextInt(700),
              date,
              k % 2 == 0 ? "UPI" : "CARD",
              new String[] {"Everyday essentials", "Weekend plans", "Monthly routine"}[k]);
        }
      }
      Forms.BudgetForm b = new Forms.BudgetForm();
      b.month = month.toString();
      b.amount = BigDecimal.valueOf(42000);
      ledger.budget(a.getId(), b);
    }
    for (String name : List.of("Food & Dining", "Shopping", "Transport")) {
      Forms.BudgetForm b = new Forms.BudgetForm();
      b.month = YearMonth.now().toString();
      b.categoryId = ids.get(name);
      b.amount = BigDecimal.valueOf(name.equals("Shopping") ? 7000 : 6000);
      ledger.budget(a.getId(), b);
    }
  }

  private void entry(
      Account a, Long cat, String type, int amount, LocalDate date, String payment, String notes) {
    Forms.Transaction f = new Forms.Transaction();
    f.amount = BigDecimal.valueOf(amount);
    f.categoryId = cat;
    f.type = type;
    f.date = date;
    f.paymentMethod = payment;
    f.notes = notes;
    ledger.save(a.getId(), f);
  }
}
