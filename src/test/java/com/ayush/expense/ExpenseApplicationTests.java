package com.ayush.expense;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ayush.expense.dto.Forms;
import com.ayush.expense.entity.*;
import com.ayush.expense.repository.*;
import com.ayush.expense.service.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ExpenseApplicationTests {
  @Autowired AccountService accounts;
  @Autowired AccountRepository repo;
  @Autowired LedgerService ledger;
  @Autowired CurrencyService currencies;
  @Autowired MockMvc mvc;
  Account a, b;

  @BeforeEach
  void setup() {
    a = create("first@test.local");
    b = create("second@test.local");
  }

  Account create(String email) {
    Forms.Register f = new Forms.Register();
    f.name = "Test User";
    f.email = email;
    f.password = "Password123!";
    f.currency = "INR";
    return accounts.register(f);
  }

  Forms.Transaction form(Account u) {
    Forms.Transaction f = new Forms.Transaction();
    f.amount = new BigDecimal("125000.00");
    f.categoryId = ledger.categories(u.getId()).get(0).getId();
    f.type = "EXPENSE";
    f.date = LocalDate.now();
    f.paymentMethod = "UPI";
    f.notes = "Coffee, cake";
    return f;
  }

  @Test
  void registrationIsEmptyAndPasswordHashed() {
    assertTrue(ledger.all(a.getId()).isEmpty());
    assertEquals(9, ledger.categories(a.getId()).size());
    assertTrue(a.getPassword().startsWith("$2a$"));
    assertNotEquals("Password123!", a.getPassword());
  }

  @Test
  void duplicateEmailRejected() {
    assertThrows(IllegalArgumentException.class, () -> create("FIRST@test.local"));
  }

  @Test
  void currenciesDefaultToInr() {
    assertEquals("INR", currencies.choices().get(0).code());
    assertTrue(currencies.choices().size() > 150);
    assertThrows(IllegalArgumentException.class, () -> currencies.validate("BAD"));
  }

  @Test
  void crudAndIsolation() {
    var f = form(a);
    ledger.save(a.getId(), f);
    var e = ledger.all(a.getId()).get(0);
    assertTrue(ledger.all(b.getId()).isEmpty());
    assertThrows(IllegalArgumentException.class, () -> ledger.entry(e.getId(), b.getId()));
    assertThrows(IllegalArgumentException.class, () -> ledger.delete(b.getId(), e.getId()));
    f.id = e.getId();
    f.amount = new BigDecimal("80.00");
    ledger.save(a.getId(), f);
    assertEquals(new BigDecimal("80.00"), ledger.entry(e.getId(), a.getId()).getAmount());
    ledger.delete(a.getId(), e.getId());
    assertTrue(ledger.all(a.getId()).isEmpty());
  }

  @Test
  void foreignCategoryRejected() {
    var f = form(b);
    assertThrows(IllegalArgumentException.class, () -> ledger.save(a.getId(), f));
  }

  @Test
  void filteringAndTotals() {
    ledger.save(a.getId(), form(a));
    assertEquals(
        1,
        ledger
            .filter(
                a.getId(),
                "coffee",
                "EXPENSE",
                null,
                LocalDate.now(),
                LocalDate.now(),
                "UPI",
                "amount")
            .size());
    assertTrue(ledger.filter(a.getId(), "", "INCOME", null, null, null, "", "newest").isEmpty());
    assertEquals(new BigDecimal("125000.00"), ledger.sum(ledger.all(a.getId()), "EXPENSE"));
  }

  @Test
  void budgetUpsertAndSpending() {
    ledger.save(a.getId(), form(a));
    Forms.BudgetForm f = new Forms.BudgetForm();
    f.amount = new BigDecimal("150000");
    ledger.budget(a.getId(), f);
    f.amount = new BigDecimal("200000");
    ledger.budget(a.getId(), f);
    assertEquals(1, ledger.budgets(a.getId()).size());
    assertEquals(
        new BigDecimal("125000.00"), ledger.spent(a.getId(), ledger.budgets(a.getId()).get(0)));
    assertTrue(ledger.budgets(b.getId()).isEmpty());
  }

  @Test
  void categoryDuplicateRejected() {
    assertThrows(IllegalArgumentException.class, () -> ledger.addCategory(a.getId(), "salary"));
  }

  @Test
  void csvEscapesFormulaAndQuotes() {
    assertEquals("\"'=1+2\"", LedgerService.csvCell("=1+2"));
    assertEquals("\"a,\"\"b\"\"\"", LedgerService.csvCell("a,\"b\""));
    assertTrue(LedgerService.csvCell("\n=1\n+2").startsWith("\"'"));
  }

  @Test
  void authenticationRequired() throws Exception {
    mvc.perform(get("/dashboard")).andExpect(status().is3xxRedirection());
  }

  @Test
  void csrfRequired() throws Exception {
    mvc.perform(post("/categories").with(user(a.getEmail())).param("name", "Travel"))
        .andExpect(status().isForbidden());
  }

  @Test
  void invalidAmountRejected() throws Exception {
    mvc.perform(
            post("/transactions/save")
                .with(user(a.getEmail()))
                .with(csrf())
                .param("amount", "-10")
                .param("categoryId", form(a).categoryId.toString())
                .param("date", LocalDate.now().toString())
                .param("type", "EXPENSE")
                .param("paymentMethod", "UPI"))
        .andExpect(status().isOk())
        .andExpect(view().name("entry-form"));
    assertTrue(ledger.all(a.getId()).isEmpty());
  }

  @Test
  void allPagesRenderWithBranding() throws Exception {
    for (String path :
        new String[] {
          "/dashboard",
          "/transactions",
          "/transactions/new",
          "/transactions/new?type=INCOME",
          "/categories",
          "/budgets",
          "/profile"
        })
      mvc.perform(get(path).with(user(a.getEmail())))
          .andExpect(status().isOk())
          .andExpect(content().string(org.hamcrest.Matchers.containsString("Developed By -")));
    for (String path : new String[] {"/login", "/register"})
      mvc.perform(get(path))
          .andExpect(status().isOk())
          .andExpect(content().string(org.hamcrest.Matchers.containsString("Developed By -")));
  }

  @Test
  void csvExportContainsOwnedEntriesOnly() throws Exception {
    ledger.save(a.getId(), form(a));
    mvc.perform(get("/transactions/export").with(user(b.getEmail())))
        .andExpect(status().isOk())
        .andExpect(
            content()
                .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Coffee"))));
    mvc.perform(get("/transactions/export").with(user(a.getEmail())))
        .andExpect(header().string("Content-Disposition", "attachment; filename=transactions.csv"))
        .andExpect(content().string(org.hamcrest.Matchers.containsString("125000.00,INR")));
  }

  @Test
  void loginAndCurrencySelection() throws Exception {
    mvc.perform(
            post("/login")
                .with(csrf())
                .param("username", a.getEmail())
                .param("password", "Password123!")
                .param("currency", "USD"))
        .andExpect(redirectedUrl("/dashboard"));
    assertEquals("USD", repo.findByEmail(a.getEmail()).orElseThrow().getCurrency());
  }

  @Test
  void profileAndPasswordValidation() {
    accounts.profile(a, "New Name", "EUR");
    assertEquals("EUR", a.getCurrency());
    assertThrows(
        IllegalArgumentException.class,
        () -> accounts.password(a, "wrong", "NewPassword!", "NewPassword!"));
    accounts.password(a, "Password123!", "NewPassword!", "NewPassword!");
    assertTrue(
        new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
            .matches("NewPassword!", a.getPassword()));
  }

  @Test
  void demoProfileProtected() {
    a.setDemo(true);
    assertThrows(IllegalArgumentException.class, () -> accounts.profile(a, "Changed", "USD"));
    assertThrows(
        IllegalArgumentException.class,
        () -> accounts.password(a, "Password123!", "NewPassword!", "NewPassword!"));
  }
  @Test
  void dateInputUsesIsoFormat() throws Exception {
    String html = mvc.perform(get("/transactions/new").with(user(a.getEmail())))
        .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    var input = java.util.regex.Pattern.compile("<input[^>]*id=\"date\"[^>]*>").matcher(html);
    assertTrue(input.find(), "Date input must render");
    assertTrue(input.group().contains("value=\"" + LocalDate.now(java.time.ZoneId.of("Asia/Kolkata")) + "\""), "Date value must be ISO formatted");

  }
}
