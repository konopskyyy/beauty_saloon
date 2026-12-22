package com.beautysaloon.app.userinterface;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.beautysaloon.app.application.user.FixtureUsers;
import com.beautysaloon.app.domain.user.Role;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthAndAdminApiTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @Test
  void publicEndpointsRemainAccessible() throws Exception {
    mockMvc.perform(get("/health")).andExpect(status().isOk());
    mockMvc
        .perform(get("/login"))
        .andExpect(status().isOk())
        .andExpect(view().name("login"))
        .andExpect(content().string(containsString("data-csrf=\"")));
  }

  @Test
  void anonymousRequestsAreRejected() throws Exception {
    mockMvc
        .perform(get("/api/auth/session"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.authenticated").value(false));
    mockMvc.perform(get("/api/admin/users")).andExpect(status().isUnauthorized());
    mockMvc.perform(get("/admin")).andExpect(status().isFound()).andExpect(redirectedUrl("/login"));
  }

  @Test
  void formLoginCreatesSessionAndUserCannotAccessAdminApi() throws Exception {
    MvcResult loginResult =
        mockMvc
            .perform(
                post("/login")
                    .with(csrf())
                    .param("email", "anna@beautysaloon.pl")
                    .param("password", FixtureUsers.USER_PASSWORD))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/panel"))
            .andReturn();
    HttpSession session = loginResult.getRequest().getSession(false);
    assertThat(session).isNotNull();

    mockMvc
        .perform(get("/panel").session((MockHttpSession) session))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("anna@beautysaloon.pl")));

    mockMvc
        .perform(get("/api/admin/users").session((MockHttpSession) session))
        .andExpect(status().isForbidden());

    mockMvc
        .perform(post("/logout").with(csrf()).session((MockHttpSession) session))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/login?logout"));

    mockMvc
        .perform(get("/api/auth/session").session((MockHttpSession) session))
        .andExpect(jsonPath("$.authenticated").value(false));
  }

  @Test
  void adminCanListFilterCreateUpdateAndDeleteUsers() throws Exception {
    MockHttpSession session = loginAsAdmin();

    MvcResult listResult =
        mockMvc
            .perform(
                get("/api/admin/users")
                    .session(session)
                    .param("range", "[0,9]")
                    .param("sort", "[\"email\",\"ASC\"]"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Range", "users 0-5/6"))
            .andReturn();
    JsonNode users = objectMapper.readTree(listResult.getResponse().getContentAsString());
    assertThat(users).hasSize(6);

    mockMvc
        .perform(
            get("/api/admin/users")
                .session(session)
                .param("filter", "{\"q\":\"anna\",\"role\":\"USER\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].email").value("anna@beautysaloon.pl"))
        .andExpect(jsonPath("$[1]").doesNotExist());

    String createBody =
        """
        {"email":"nowa@beautysaloon.pl","firstName":"Nowa","lastName":"Klientka",
         "password":"Password123!","role":"USER","active":true}
        """;
    MvcResult createResult =
        mockMvc
            .perform(
                post("/api/admin/users")
                    .session(session)
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(createBody))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.email").value("nowa@beautysaloon.pl"))
            .andReturn();
    long createdId =
        objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

    mockMvc
        .perform(
            post("/api/admin/users")
                .session(session)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(createBody))
        .andExpect(status().isConflict());

    mockMvc
        .perform(
            put("/api/admin/users/{id}", createdId)
                .session(session)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"role\":\"ADMIN\",\"active\":false}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.role").value("ADMIN"))
        .andExpect(jsonPath("$.active").value(false));

    mockMvc
        .perform(delete("/api/admin/users/{id}", createdId).session(session).with(csrf()))
        .andExpect(status().isOk());
    mockMvc
        .perform(get("/api/admin/users/{id}", createdId).session(session))
        .andExpect(status().isNotFound());
  }

  @Test
  void adminCannotLockHimselfOut() throws Exception {
    MockHttpSession session = loginAsAdmin();
    long adminId = findIdByEmail(session, "admin@beautysaloon.pl");

    mockMvc
        .perform(delete("/api/admin/users/{id}", adminId).session(session).with(csrf()))
        .andExpect(status().isBadRequest());

    mockMvc
        .perform(
            put("/api/admin/users/{id}", adminId)
                .session(session)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"role\":\"USER\"}"))
        .andExpect(status().isBadRequest());
  }

  private MockHttpSession loginAsAdmin() throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                post("/api/auth/login")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"email\":\"admin@beautysaloon.pl\",\"password\":\""
                            + FixtureUsers.ADMIN_PASSWORD
                            + "\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.authenticated").value(true))
            .andExpect(jsonPath("$.role").value(Role.ADMIN.name()))
            .andExpect(jsonPath("$.csrfToken").isNotEmpty())
            .andReturn();
    return (MockHttpSession) result.getRequest().getSession(false);
  }

  private long findIdByEmail(MockHttpSession session, String email) throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                get("/api/admin/users")
                    .session(session)
                    .param("filter", "{\"q\":\"" + email + "\"}"))
            .andExpect(status().isOk())
            .andReturn();
    return objectMapper
        .readTree(result.getResponse().getContentAsString())
        .get(0)
        .get("id")
        .asLong();
  }
}
