package com.ayush.expense.exception;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
public class FriendlyErrors {
  @ExceptionHandler({
    IllegalArgumentException.class,
    org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class
  })
  public String invalid(Exception e, Model m, HttpServletResponse response) {
    response.setStatus(400);
    m.addAttribute(
        "message",
        e instanceof IllegalArgumentException
            ? e.getMessage()
            : "Please check the supplied date or number.");
    return "error";
  }

  @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
  public String conflict(Model m, HttpServletResponse response) {
    response.setStatus(409);
    m.addAttribute(
        "message",
        "That value already exists or conflicts with an existing record. Please try again.");
    return "error";
  }
}
