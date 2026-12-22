package com.beautysaloon.app.userinterface.web.account;

import com.beautysaloon.app.application.user.OwnAccountQuery;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Account read endpoints strictly scoped to the authenticated user (no password data). */
@RestController
@RequestMapping("/api/accounts")
public class OwnAccountController {

  private final OwnAccountQuery ownAccountQuery;

  public OwnAccountController(OwnAccountQuery ownAccountQuery) {
    this.ownAccountQuery = ownAccountQuery;
  }

  @GetMapping("/me")
  public OwnAccountResponse me(Authentication authentication) {
    return OwnAccountResponse.from(ownAccountQuery.byEmail(authentication.getName()));
  }

  @GetMapping("/{id}")
  public OwnAccountResponse byId(@PathVariable Long id, Authentication authentication) {
    return OwnAccountResponse.from(ownAccountQuery.byIdForOwner(id, authentication.getName()));
  }
}
