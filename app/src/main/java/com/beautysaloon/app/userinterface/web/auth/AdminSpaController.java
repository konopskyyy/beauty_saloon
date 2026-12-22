package com.beautysaloon.app.userinterface.web.auth;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminSpaController {

  private static final String SPA_INDEX = "/admin-static/index.html";

  @GetMapping({"/admin", "/admin/{path:[^\\.]*}"})
  public void forwardToSpa(HttpServletRequest request, HttpServletResponse response)
      throws ServletException, IOException {
    request.getRequestDispatcher(SPA_INDEX).forward(request, response);
  }
}
