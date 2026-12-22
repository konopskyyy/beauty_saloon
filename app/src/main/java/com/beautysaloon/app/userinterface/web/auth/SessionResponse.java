package com.beautysaloon.app.userinterface.web.auth;

import com.beautysaloon.app.application.user.SessionUserQuery.SessionUser;
import com.beautysaloon.app.domain.user.Role;
import java.util.List;

public record SessionResponse(
    boolean authenticated,
    String email,
    String firstName,
    String lastName,
    Role role,
    List<String> authorities,
    String csrfToken) {

  public static SessionResponse anonymous(String csrfToken) {
    return new SessionResponse(false, null, null, null, null, List.of(), csrfToken);
  }

  public static SessionResponse of(SessionUser user, String csrfToken) {
    return new SessionResponse(
        true,
        user.email(),
        user.firstName(),
        user.lastName(),
        user.role(),
        List.of(user.role().authority()),
        csrfToken);
  }
}
