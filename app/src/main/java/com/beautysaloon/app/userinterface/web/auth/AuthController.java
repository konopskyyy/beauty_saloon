package com.beautysaloon.app.userinterface.web.auth;

import com.beautysaloon.app.application.user.SessionUserQuery;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private static final Logger LOG = LoggerFactory.getLogger(AuthController.class);

  private final AuthenticationManager authenticationManager;
  private final SessionUserQuery sessionUserQuery;
  private final HttpSessionSecurityContextRepository securityContextRepository =
      new HttpSessionSecurityContextRepository();

  public AuthController(
      AuthenticationManager authenticationManager, SessionUserQuery sessionUserQuery) {
    this.authenticationManager = authenticationManager;
    this.sessionUserQuery = sessionUserQuery;
  }

  @GetMapping("/session")
  public SessionResponse session(Authentication authentication, HttpServletRequest request) {
    String csrfToken = csrfToken(request);
    if (authentication == null || !authentication.isAuthenticated()) {
      return SessionResponse.anonymous(csrfToken);
    }
    return sessionUserQuery
        .byEmail(authentication.getName())
        .map(user -> SessionResponse.of(user, csrfToken))
        .orElseGet(() -> SessionResponse.anonymous(csrfToken));
  }

  @PostMapping("/login")
  public SessionResponse login(
      @Valid @RequestBody LoginRequest request,
      HttpServletRequest httpRequest,
      HttpServletResponse httpResponse) {
    Authentication authentication;
    try {
      authentication =
          authenticationManager.authenticate(
              new UsernamePasswordAuthenticationToken(request.email().trim(), request.password()));
    } catch (RuntimeException exception) {
      LOG.debug("Authentication failed for {}", request.email(), exception);
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
    }
    if (httpRequest.getSession(false) != null) {
      httpRequest.changeSessionId();
    }
    SecurityContext context = SecurityContextHolder.createEmptyContext();
    context.setAuthentication(authentication);
    SecurityContextHolder.setContext(context);
    securityContextRepository.saveContext(context, httpRequest, httpResponse);
    return sessionUserQuery
        .byEmail(authentication.getName())
        .map(user -> SessionResponse.of(user, csrfToken(httpRequest)))
        .orElseThrow(
            () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
  }

  @PostMapping("/logout")
  public void logout(
      HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
    new SecurityContextLogoutHandler().logout(request, response, authentication);
  }

  private static String csrfToken(HttpServletRequest request) {
    CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
    return token == null ? null : token.getToken();
  }
}
