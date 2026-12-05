package com.ayush.expense.controller;

import com.ayush.expense.service.*;
import java.security.Principal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
public class GlobalModel {
  private final AccountService accounts;
  private final CurrencyService currencies;
  private final LedgerService ledger;

  public GlobalModel(AccountService a, CurrencyService c, LedgerService l) {
    accounts = a;
    currencies = c;
    ledger = l;
  }

  @ModelAttribute
  public void shared(Model m, Principal p) {
    m.addAttribute("currencies", currencies.choices());
    m.addAttribute("paymentMethods", java.util.List.of("UPI", "CASH", "CARD", "BANK", "OTHER"));
    if (p != null) {
      var a = accounts.current(p.getName());
      m.addAttribute("account", a);
      var cs = ledger.categories(a.getId());
      m.addAttribute("categories", cs);
      java.util.Map<Long, String> names = new java.util.HashMap<>();
      cs.forEach(c -> names.put(c.getId(), c.getName()));
      m.addAttribute("categoryNames", names);
    }
  }
}
