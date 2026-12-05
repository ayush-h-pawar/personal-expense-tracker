package com.ayush.expense.controller;

import com.ayush.expense.dto.Forms;
import com.ayush.expense.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {
  private final AccountService accounts;
  private final boolean demo;

  public AuthController(
      AccountService a,
      @org.springframework.beans.factory.annotation.Value("${app.demo-enabled}") boolean d) {
    accounts = a;
    demo = d;
  }

  @GetMapping("/login")
  String login(Model m) {
    m.addAttribute("demoEnabled", demo);
    return "login";
  }

  @GetMapping("/register")
  String register(Model m) {
    m.addAttribute("form", new Forms.Register());
    return "register";
  }

  @PostMapping("/register")
  String register(@Valid @ModelAttribute("form") Forms.Register f, BindingResult errors) {
    if (errors.hasErrors()) return "register";
    try {
      accounts.register(f);
    } catch (IllegalArgumentException e) {
      errors.reject("registration", e.getMessage());
      return "register";
    }
    return "redirect:/login?registered";
  }
}
