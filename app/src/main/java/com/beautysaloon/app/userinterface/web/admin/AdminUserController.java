package com.beautysaloon.app.userinterface.web.admin;

import com.beautysaloon.app.application.user.AdminUserQuery;
import com.beautysaloon.app.application.user.AdminUserService;
import com.beautysaloon.app.domain.user.User;
import com.beautysaloon.app.domain.user.UserQuery;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

  private static final String CONTENT_RANGE_UNIT = "users";

  private final AdminUserQuery adminUserQuery;
  private final AdminUserService adminUserService;
  private final ObjectMapper objectMapper;

  public AdminUserController(
      AdminUserQuery adminUserQuery, AdminUserService adminUserService, ObjectMapper objectMapper) {
    this.adminUserQuery = adminUserQuery;
    this.adminUserService = adminUserService;
    this.objectMapper = objectMapper;
  }

  @GetMapping
  public ResponseEntity<List<UserResponse>> list(
      @RequestParam(required = false) String filter,
      @RequestParam(required = false) String sort,
      @RequestParam(required = false) String range) {
    AdminUserQueryParams params = AdminUserQueryParams.parse(filter, sort, range, objectMapper);
    UserQuery.Page page = adminUserQuery.list(params.filter(), params.sort(), params.range());
    List<UserResponse> data = page.content().stream().map(UserResponse::from).toList();
    int from = page.offset();
    int last = page.total() == 0 ? from : from + data.size() - 1;
    return ResponseEntity.ok()
        .header(
            HttpHeaders.CONTENT_RANGE,
            CONTENT_RANGE_UNIT + " " + from + "-" + last + "/" + page.total())
        .body(data);
  }

  @GetMapping("/{id}")
  public UserResponse getOne(@PathVariable Long id) {
    return UserResponse.from(adminUserService.getById(id));
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
    return UserResponse.from(adminUserService.create(request.toCommand()));
  }

  @PutMapping("/{id}")
  public UserResponse update(
      @PathVariable Long id,
      @Valid @RequestBody UpdateUserRequest request,
      Authentication authentication) {
    User updated = adminUserService.update(id, request.toCommand(), authentication.getName());
    return UserResponse.from(updated);
  }

  @DeleteMapping("/{id}")
  public UserResponse delete(@PathVariable Long id, Authentication authentication) {
    User deleted = adminUserService.delete(id, authentication.getName());
    return UserResponse.from(deleted);
  }
}
