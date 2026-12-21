package com.beautysaloon.app.auth;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

  private static final String LOGIN_VIEW = "login";
  private static final String PAGE_TITLE_ATTRIBUTE = "pageTitle";
  private static final String LOGIN_PAGE_TITLE = "Beauty Saloon - Logowanie";

  @GetMapping({"/", "/login"})
  public String login(Model model) {
    model.addAttribute(PAGE_TITLE_ATTRIBUTE, LOGIN_PAGE_TITLE);
    return LOGIN_VIEW;
  }
}
