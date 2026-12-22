package com.beautysaloon.app.userinterface.web.auth;

import com.beautysaloon.app.application.user.SessionUserQuery;
import com.beautysaloon.app.domain.user.Role;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

  private static final String LOGIN_VIEW = "login";
  private static final String PANEL_VIEW = "panel";
  private static final String PAGE_TITLE_ATTRIBUTE = "pageTitle";
  private static final String LOGIN_PAGE_TITLE = "Beauty Saloon - Logowanie";
  private static final String PANEL_PAGE_TITLE = "Beauty Saloon - Panel";

  private final SessionUserQuery sessionUserQuery;

  public LoginController(SessionUserQuery sessionUserQuery) {
    this.sessionUserQuery = sessionUserQuery;
  }

  @GetMapping("/")
  public String home(Authentication authentication) {
    return authentication != null && authentication.isAuthenticated()
        ? "redirect:/panel"
        : "redirect:/login";
  }

  @GetMapping("/login")
  public String login(
      @RequestParam(required = false) String error,
      @RequestParam(required = false) String logout,
      @RequestParam(required = false) String expired,
      Authentication authentication,
      HttpServletRequest request,
      Model model) {
    if (authentication != null && authentication.isAuthenticated()) {
      return "redirect:/panel";
    }
    model.addAttribute(PAGE_TITLE_ATTRIBUTE, LOGIN_PAGE_TITLE);
    model.addAttribute("csrfToken", csrfToken(request));
    model.addAttribute("loginError", error != null);
    model.addAttribute("loggedOut", logout != null);
    model.addAttribute("sessionExpired", expired != null);
    return LOGIN_VIEW;
  }

  @GetMapping("/panel")
  public String panel(Authentication authentication, HttpServletRequest request, Model model) {
    if (authentication == null || !authentication.isAuthenticated()) {
      return "redirect:/login";
    }
    String email = authentication.getName();
    SessionUserQuery.SessionUser user = sessionUserQuery.byEmail(email).orElse(null);
    model.addAttribute(PAGE_TITLE_ATTRIBUTE, PANEL_PAGE_TITLE);
    model.addAttribute("csrfToken", csrfToken(request));
    model.addAttribute("email", user != null ? user.email() : email);
    model.addAttribute("firstName", user != null ? user.firstName() : email);
    model.addAttribute("isAdmin", user != null && user.role() == Role.ADMIN);
    return PANEL_VIEW;
  }

  private static String csrfToken(HttpServletRequest request) {
    CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
    return token == null ? null : token.getToken();
  }
}
