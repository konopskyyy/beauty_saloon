package com.beautysaloon.app.infrastructure.seed;

import com.beautysaloon.app.application.user.FixtureUsers;
import com.beautysaloon.app.application.user.UserSeeder;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile({"dev", "test"})
public class UserFixtures implements ApplicationRunner {

  private final UserSeeder userSeeder;

  public UserFixtures(UserSeeder userSeeder) {
    this.userSeeder = userSeeder;
  }

  @Override
  public void run(ApplicationArguments args) {
    userSeeder.seed(FixtureUsers.ALL);
  }
}
