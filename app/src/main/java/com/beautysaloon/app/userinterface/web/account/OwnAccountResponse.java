package com.beautysaloon.app.userinterface.web.account;

import com.beautysaloon.app.application.user.OwnAccountQuery.OwnAccount;
import com.beautysaloon.app.domain.user.Role;
import java.time.Instant;

public record OwnAccountResponse(
    Long id,
    String email,
    String firstName,
    String lastName,
    Role role,
    boolean active,
    Instant createdAt) {

  public static OwnAccountResponse from(OwnAccount account) {
    return new OwnAccountResponse(
        account.id(),
        account.email(),
        account.firstName(),
        account.lastName(),
        account.role(),
        account.active(),
        account.createdAt());
  }
}
