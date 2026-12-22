package com.beautysaloon.app.application.user;

import com.beautysaloon.app.domain.user.Role;
import java.util.List;

/** Development/test fixture definitions. Never loaded automatically outside dev/test profiles. */
public final class FixtureUsers {

  public static final String ADMIN_PASSWORD = "Admin123!";
  public static final String USER_PASSWORD = "User123!";

  public static final List<UserSeeder.FixtureUser> ALL =
      List.of(
          new UserSeeder.FixtureUser(
              "admin@beautysaloon.pl", "Alicja", "Nowak", ADMIN_PASSWORD, Role.ADMIN),
          new UserSeeder.FixtureUser(
              "manager@beautysaloon.pl", "Marek", "Kowalski", ADMIN_PASSWORD, Role.ADMIN),
          new UserSeeder.FixtureUser(
              "anna@beautysaloon.pl", "Anna", "Wiśniewska", USER_PASSWORD, Role.USER),
          new UserSeeder.FixtureUser(
              "katarzyna@beautysaloon.pl", "Katarzyna", "Zielińska", USER_PASSWORD, Role.USER),
          new UserSeeder.FixtureUser(
              "maria@beautysaloon.pl", "Maria", "Dąbrowska", USER_PASSWORD, Role.USER),
          new UserSeeder.FixtureUser(
              "piotr@beautysaloon.pl", "Piotr", "Lewandowski", USER_PASSWORD, Role.USER));

  private FixtureUsers() {}
}
