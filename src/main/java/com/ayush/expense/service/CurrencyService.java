package com.ayush.expense.service;

import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class CurrencyService {
  public record Choice(String code, String label) {}

  public List<Choice> choices() {
    return Currency.getAvailableCurrencies().stream()
        .sorted(
            Comparator.comparing((Currency c) -> !c.getCurrencyCode().equals("INR"))
                .thenComparing(c -> c.getDisplayName(Locale.ENGLISH)))
        .map(
            c ->
                new Choice(
                    c.getCurrencyCode(),
                    c.getSymbol(
                            c.getCurrencyCode().equals("INR")
                                ? Locale.forLanguageTag("en-IN")
                                : Locale.ENGLISH)
                        + " "
                        + c.getCurrencyCode()
                        + " - "
                        + c.getDisplayName(Locale.ENGLISH)))
        .toList();
  }

  public String validate(String code) {
    try {
      return Currency.getInstance(code).getCurrencyCode();
    } catch (Exception e) {
      throw new IllegalArgumentException("Please select a valid currency.");
    }
  }
}
