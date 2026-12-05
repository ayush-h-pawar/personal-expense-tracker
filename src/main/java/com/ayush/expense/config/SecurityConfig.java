package com.ayush.expense.config;

import com.ayush.expense.repository.AccountRepository;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  UserDetailsService userDetailsService(AccountRepository repo) {
    return email ->
        repo.findByEmail(email.trim().toLowerCase(java.util.Locale.ROOT))
            .map(
                a ->
                    User.withUsername(a.getEmail()).password(a.getPassword()).roles("USER").build())
            .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials"));
  }

  @Bean
  SecurityFilterChain security(
      HttpSecurity http,
      AccountRepository repo,
      @org.springframework.beans.factory.annotation.Value("${app.remember-key}") String key)
      throws Exception {
    http.authorizeHttpRequests(
            a ->
                a.requestMatchers("/login", "/register", "/css/**", "/js/**", "/error")
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .formLogin(
            f ->
                f.loginPage("/login")
                    .successHandler(
                        (request, response, auth) -> {
                          String code = request.getParameter("currency");
                          if (code != null) {
                            try {
                              java.util.Currency.getInstance(code);
                              var a = repo.findByEmail(auth.getName()).orElseThrow();
                              if (!a.getDemo()) {
                                a.setCurrency(code);
                                repo.save(a);
                              }
                            } catch (IllegalArgumentException ignored) {
                            }
                          }
                          response.sendRedirect(request.getContextPath() + "/dashboard");
                        })
                    .failureUrl("/login?error"))
        .rememberMe(r -> r.key(key).tokenValiditySeconds(604800))
        .logout(
            l -> l.logoutSuccessUrl("/login?logout").deleteCookies("JSESSIONID", "remember-me"));
    return http.build();
  }
}
