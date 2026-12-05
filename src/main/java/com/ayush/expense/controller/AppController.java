package com.ayush.expense.controller;

import com.ayush.expense.dto.Forms;
import com.ayush.expense.entity.*;
import com.ayush.expense.service.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AppController {
  private final AccountService accounts;
  private final LedgerService ledger;

  public AppController(AccountService a, LedgerService l) {
    accounts = a;
    ledger = l;
  }

  private Account user(Principal p) {
    return accounts.current(p.getName());
  }

  @GetMapping("/")
  String home() {
    return "redirect:/dashboard";
  }

  @GetMapping("/dashboard")
  String dashboard(Principal p, Model m) {
    Long u = user(p).getId();
    var all = ledger.all(u);
    var income = ledger.sum(all, "INCOME");
    var expense = ledger.sum(all, "EXPENSE");
    m.addAttribute("income", income);
    m.addAttribute("expense", expense);
    m.addAttribute("balance", income.subtract(expense));
    m.addAttribute(
        "monthExpense",
        ledger.sum(
            all.stream().filter(e -> YearMonth.from(e.getDate()).equals(YearMonth.now())).toList(),
            "EXPENSE"));
    m.addAttribute("recent", all.stream().limit(6).toList());
    List<String> labels = new ArrayList<>();
    List<BigDecimal> ins = new ArrayList<>(), outs = new ArrayList<>();
    for (int i = 5; i >= 0; i--) {
      var month = YearMonth.now().minusMonths(i);
      labels.add(month.format(java.time.format.DateTimeFormatter.ofPattern("MMM yyyy")));
      var es = all.stream().filter(e -> YearMonth.from(e.getDate()).equals(month)).toList();
      ins.add(ledger.sum(es, "INCOME"));
      outs.add(ledger.sum(es, "EXPENSE"));
    }
    m.addAttribute("chartLabels", labels);
    m.addAttribute("chartIncome", ins);
    m.addAttribute("chartExpenses", outs);
    List<String> cats = new ArrayList<>();
    List<BigDecimal> amounts = new ArrayList<>();
    for (var c : ledger.categories(u)) {
      var value =
          ledger.sum(
              all.stream()
                  .filter(
                      e ->
                          e.getCategoryId().equals(c.getId())
                              && YearMonth.from(e.getDate()).equals(YearMonth.now()))
                  .toList(),
              "EXPENSE");
      if (value.signum() > 0) {
        cats.add(c.getName());
        amounts.add(value);
      }
    }
    m.addAttribute("chartCategories", cats);
    m.addAttribute("chartAmounts", amounts);
    return "dashboard";
  }

  @GetMapping("/transactions")
  String transactions(
      Principal p,
      Model m,
      @RequestParam(defaultValue = "") String q,
      @RequestParam(defaultValue = "") String type,
      @RequestParam(required = false) Long category,
      @RequestParam(required = false) LocalDate from,
      @RequestParam(required = false) LocalDate to,
      @RequestParam(defaultValue = "") String payment,
      @RequestParam(defaultValue = "newest") String sort,
      @RequestParam(defaultValue = "0") int page) {
    var result = ledger.page(user(p).getId(), q, type, category, from, to, payment, sort, page);
    int pages = Math.max(1, result.getTotalPages());
    int current = Math.max(0, Math.min(page, pages - 1));
    if (current != page)
      result = ledger.page(user(p).getId(), q, type, category, from, to, payment, sort, current);
    m.addAttribute("entries", result.getContent());
    m.addAttribute("page", current);
    m.addAttribute("pages", pages);
    m.addAttribute("total", result.getTotalElements());
    m.addAttribute("q", q);
    m.addAttribute("type", type);
    m.addAttribute("selectedCategory", category);
    m.addAttribute("from", from);
    m.addAttribute("to", to);
    m.addAttribute("payment", payment);
    m.addAttribute("sort", sort);
    return "transactions";
  }

  @GetMapping("/transactions/new")
  String add(Model m, @RequestParam(defaultValue = "EXPENSE") String type) {
    Forms.Transaction f = new Forms.Transaction();
    f.type = type.equals("INCOME") ? "INCOME" : "EXPENSE";
    m.addAttribute("form", f);
    return "entry-form";
  }

  @GetMapping("/transactions/{id}/edit")
  String edit(@PathVariable Long id, Principal p, Model m) {
    var e = ledger.entry(id, user(p).getId());
    Forms.Transaction f = new Forms.Transaction();
    f.id = e.getId();
    f.amount = e.getAmount();
    f.categoryId = e.getCategoryId();
    f.type = e.getType();
    f.date = e.getDate();
    f.paymentMethod = e.getPaymentMethod();
    f.notes = e.getNotes();
    m.addAttribute("form", f);
    return "entry-form";
  }

  @PostMapping("/transactions/save")
  String save(
      @Valid @ModelAttribute("form") Forms.Transaction f,
      BindingResult errors,
      Principal p,
      RedirectAttributes flash) {
    if (errors.hasErrors()) return "entry-form";
    try {
      ledger.save(user(p).getId(), f);
    } catch (IllegalArgumentException e) {
      errors.reject("entry", e.getMessage());
      return "entry-form";
    }
    flash.addFlashAttribute("success", "Transaction saved successfully.");
    return "redirect:/transactions";
  }

  @PostMapping("/transactions/{id}/delete")
  String delete(@PathVariable Long id, Principal p, RedirectAttributes flash) {
    ledger.delete(user(p).getId(), id);
    flash.addFlashAttribute("success", "Transaction deleted.");
    return "redirect:/transactions";
  }

  @GetMapping("/transactions/export")
  ResponseEntity<String> export(
      Principal p,
      @RequestParam(defaultValue = "") String q,
      @RequestParam(defaultValue = "") String type,
      @RequestParam(required = false) Long category,
      @RequestParam(required = false) LocalDate from,
      @RequestParam(required = false) LocalDate to,
      @RequestParam(defaultValue = "") String payment,
      @RequestParam(defaultValue = "newest") String sort) {
    var a = user(p);
    Map<Long, String> names = new HashMap<>();
    ledger.categories(a.getId()).forEach(c -> names.put(c.getId(), c.getName()));
    StringBuilder csv =
        new StringBuilder("Date,Type,Category,Amount,Currency,Payment method,Notes\r\n");
    for (var e : ledger.filter(a.getId(), q, type, category, from, to, payment, sort)) {
      csv.append(
              String.join(
                  ",",
                  List.of(
                      e.getDate().toString(),
                      e.getType(),
                      LedgerService.csvCell(names.get(e.getCategoryId())),
                      e.getAmount().toPlainString(),
                      a.getCurrency(),
                      e.getPaymentMethod(),
                      LedgerService.csvCell(e.getNotes()))))
          .append("\r\n");
    }
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=transactions.csv")
        .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
        .body("\uFEFF" + csv);
  }

  @GetMapping("/categories")
  String categories() {
    return "categories";
  }

  @PostMapping("/categories")
  String category(@RequestParam String name, Principal p, RedirectAttributes f) {
    try {
      ledger.addCategory(user(p).getId(), name);
      f.addFlashAttribute("success", "Category added.");
    } catch (IllegalArgumentException e) {
      f.addFlashAttribute("error", e.getMessage());
    }
    return "redirect:/categories";
  }

  private void budgetModel(Principal p, Model m) {
    Long u = user(p).getId();
    var bs = ledger.budgets(u);
    m.addAttribute("budgets", bs);
    Map<Long, BigDecimal> spent = new HashMap<>();
    Map<Long, Integer> progress = new HashMap<>();
    for (var b : bs) {
      var s = ledger.spent(u, b);
      spent.put(b.getId(), s);
      progress.put(
          b.getId(),
          s.multiply(BigDecimal.valueOf(100))
              .divide(b.getAmount(), 0, java.math.RoundingMode.HALF_UP)
              .min(BigDecimal.valueOf(1000000))
              .intValue());
    }
    m.addAttribute("spent", spent);
    m.addAttribute("progress", progress);
  }

  @GetMapping("/budgets")
  String budgets(Principal p, Model m) {
    budgetModel(p, m);
    m.addAttribute("form", new Forms.BudgetForm());
    return "budgets";
  }

  @PostMapping("/budgets")
  String budget(
      @Valid @ModelAttribute("form") Forms.BudgetForm f,
      BindingResult errors,
      Principal p,
      Model m,
      RedirectAttributes flash) {
    if (!errors.hasErrors()) {
      try {
        ledger.budget(user(p).getId(), f);
        flash.addFlashAttribute("success", "Monthly budget saved.");
        return "redirect:/budgets";
      } catch (IllegalArgumentException e) {
        errors.reject("budget", e.getMessage());
      }
    }
    budgetModel(p, m);
    return "budgets";
  }

  @PostMapping("/budgets/{id}/delete")
  String deleteBudget(@PathVariable Long id, Principal p, RedirectAttributes f) {
    ledger.deleteBudget(user(p).getId(), id);
    f.addFlashAttribute("success", "Budget deleted.");
    return "redirect:/budgets";
  }

  @GetMapping("/profile")
  String profile() {
    return "profile";
  }

  @PostMapping("/profile")
  String profile(
      Principal p, @RequestParam String name, @RequestParam String currency, RedirectAttributes f) {
    try {
      accounts.profile(user(p), name, currency);
      f.addFlashAttribute("success", "Profile updated. Currency changes formatting only.");
    } catch (IllegalArgumentException e) {
      f.addFlashAttribute("error", e.getMessage());
    }
    return "redirect:/profile";
  }

  @PostMapping("/profile/password")
  String password(
      Principal p,
      @RequestParam String currentPassword,
      @RequestParam String newPassword,
      @RequestParam String confirmPassword,
      RedirectAttributes f,
      jakarta.servlet.http.HttpServletRequest request) {
    try {
      accounts.password(user(p), currentPassword, newPassword, confirmPassword);
      request.getSession().invalidate();
      org.springframework.security.core.context.SecurityContextHolder.clearContext();
      return "redirect:/login?passwordChanged";
    } catch (IllegalArgumentException e) {
      f.addFlashAttribute("error", e.getMessage());
      return "redirect:/profile";
    }
  }
}
