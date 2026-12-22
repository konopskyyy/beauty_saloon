package com.beautysaloon.app.userinterface.cli;

import com.beautysaloon.app.application.user.AdminUserQuery;
import com.beautysaloon.app.application.user.AdminUserService;
import com.beautysaloon.app.application.user.CreateUserCommand;
import com.beautysaloon.app.application.user.FixtureUsers;
import com.beautysaloon.app.application.user.UserSeeder;
import com.beautysaloon.app.domain.user.Role;
import com.beautysaloon.app.domain.user.User;
import com.beautysaloon.app.domain.user.UserQuery;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * CLI entry point for user administration. Usage examples:
 *
 * <p>{@code --create-user
 * email=jan@beautysaloon.pl;firstName=Jan;lastName=Kowalski;password=Password123!;role=USER}
 *
 * <p>{@code --list-users} , {@code --list-users search=anna} , {@code --seed-users}
 */
@Component
public class UserCliRunner implements ApplicationRunner {

  private static final String CREATE_USER = "--create-user";
  private static final String LIST_USERS = "--list-users";
  private static final String SEED_USERS = "--seed-users";
  private static final String HELP = "--help";
  private static final int DEFAULT_LIST_LIMIT = 50;

  private final AdminUserService adminUserService;
  private final AdminUserQuery adminUserQuery;
  private final UserSeeder userSeeder;

  public UserCliRunner(
      AdminUserService adminUserService, AdminUserQuery adminUserQuery, UserSeeder userSeeder) {
    this.adminUserService = adminUserService;
    this.adminUserQuery = adminUserQuery;
    this.userSeeder = userSeeder;
  }

  @Override
  public void run(ApplicationArguments args) {
    String[] sourceArgs = args.getSourceArgs();
    if (sourceArgs.length > 0) {
      execute(sourceArgs, System.out);
    }
  }

  void execute(String[] args, PrintStream out) {
    for (String arg : args) {
      if (arg.equals(HELP)) {
        printUsage(out);
        return;
      }
      if (arg.startsWith(CREATE_USER + "=")) {
        createUser(arg.substring(CREATE_USER.length() + 1), out);
      } else if (arg.equals(LIST_USERS) || arg.startsWith(LIST_USERS + "=")) {
        listUsers(arg.equals(LIST_USERS) ? "" : arg.substring(LIST_USERS.length() + 1), out);
      } else if (arg.equals(SEED_USERS)) {
        int created = userSeeder.seed(FixtureUsers.ALL);
        out.println("Created " + created + " fixture user(s).");
      } else {
        out.println("Unknown argument: " + arg);
        printUsage(out);
        return;
      }
    }
  }

  private void createUser(String payload, PrintStream out) {
    Map<String, String> fields = parseFields(payload);
    CreateUserCommand command =
        new CreateUserCommand(
            require(fields, "email"),
            require(fields, "firstName"),
            require(fields, "lastName"),
            require(fields, "password"),
            Role.valueOf(require(fields, "role").toUpperCase(Locale.ROOT)),
            !"false".equalsIgnoreCase(fields.getOrDefault("active", "true")));
    User created = adminUserService.create(command);
    out.printf(
        "Created user #%d: %s (%s)%n", created.getId(), created.getEmail(), created.getRole());
  }

  private void listUsers(String payload, PrintStream out) {
    Map<String, String> fields = parseFields(payload);
    UserQuery.Page page =
        adminUserQuery.list(
            new UserQuery.Filter(fields.get("search"), null, null, null),
            UserQuery.Sort.byId(),
            UserQuery.Range.first(DEFAULT_LIST_LIMIT));
    out.printf("Users (%d total):%n", page.total());
    for (User user : page.content()) {
      out.printf(
          "  #%d %s %s <%s> role=%s active=%s%n",
          user.getId(),
          user.getFirstName(),
          user.getLastName(),
          user.getEmail(),
          user.getRole(),
          user.isActive());
    }
  }

  private static Map<String, String> parseFields(String payload) {
    Map<String, String> fields = new HashMap<>();
    if (payload == null || payload.isBlank()) {
      return fields;
    }
    for (String pair : payload.split(";")) {
      int separator = pair.indexOf('=');
      if (separator <= 0) {
        throw new IllegalArgumentException("Invalid CLI field: " + pair);
      }
      fields.put(pair.substring(0, separator).trim(), pair.substring(separator + 1).trim());
    }
    return fields;
  }

  private static String require(Map<String, String> fields, String name) {
    String value = fields.get(name);
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("Missing required field: " + name);
    }
    return value;
  }

  private static void printUsage(PrintStream out) {
    out.println("User CLI commands:");
    out.println(
        "  --create-user email=...;firstName=...;lastName=...;password=...;role=USER|ADMIN[;active=true|false]");
    out.println("  --list-users[=search=...]");
    out.println("  --seed-users");
    out.println("  --help");
  }
}
