package com.beautysaloon.app.health;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.beautysaloon.app.application.health.DatabaseHealthQuery;
import com.beautysaloon.app.domain.health.DatabaseStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HealthModuleTest {

  @Autowired private DatabaseHealthQuery databaseHealthQuery;

  @Autowired private MockMvc mockMvc;

  @Test
  void databaseQueryReportsAvailableDatabase() {
    assertThat(databaseHealthQuery.check().database()).isEqualTo(DatabaseStatus.UP);
  }

  @Test
  void healthEndpointIncludesDatabaseStatus() throws Exception {
    mockMvc
        .perform(get("/health"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("ok"))
        .andExpect(jsonPath("$.database").value("up"));
  }
}
