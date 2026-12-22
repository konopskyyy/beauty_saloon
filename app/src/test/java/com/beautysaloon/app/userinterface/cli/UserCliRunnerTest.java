package com.beautysaloon.app.userinterface.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class UserCliRunnerTest {

  @Autowired private UserCliRunner userCliRunner;

  @Test
  void cliCreatesAndListsUsers() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    PrintStream printStream = new PrintStream(out, true, StandardCharsets.UTF_8);

    userCliRunner.execute(
        new String[] {
          "--create-user=email=cli@beautysaloon.pl;firstName=Cli;lastName=User;password=Password123!;role=USER"
        },
        printStream);
    userCliRunner.execute(new String[] {"--list-users=search=cli@beautysaloon.pl"}, printStream);

    String output = out.toString(StandardCharsets.UTF_8);
    assertThat(output)
        .contains("Created user #")
        .contains("cli@beautysaloon.pl")
        .contains("role=USER");
  }
}
