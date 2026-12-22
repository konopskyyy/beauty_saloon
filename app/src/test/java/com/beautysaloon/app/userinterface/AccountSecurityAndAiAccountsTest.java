package com.beautysaloon.app.userinterface;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.beautysaloon.app.application.user.FixtureUsers;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AccountSecurityAndAiAccountsTest {

  private static final String USER_EMAIL = "anna@beautysaloon.pl";
  private static final String OTHER_USER_EMAIL = "piotr@beautysaloon.pl";
  private static final String ADMIN_EMAIL = "admin@beautysaloon.pl";

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;
  @Autowired private JdbcTemplate jdbcTemplate;

  @Test
  void userCanReadOnlyOwnAccount() throws Exception {
    MockHttpSession userSession = login(USER_EMAIL, FixtureUsers.USER_PASSWORD);
    long ownId = findUserIdByEmailAsAdmin(USER_EMAIL);
    long otherId = findUserIdByEmailAsAdmin(OTHER_USER_EMAIL);

    mockMvc
        .perform(get("/api/accounts/me").session(userSession))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value(USER_EMAIL))
        .andExpect(jsonPath("$.id").value(ownId))
        .andExpect(jsonPath("$.password").doesNotExist())
        .andExpect(jsonPath("$.passwordHash").doesNotExist());

    mockMvc
        .perform(get("/api/accounts/{id}", ownId).session(userSession))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value(USER_EMAIL));

    mockMvc
        .perform(get("/api/accounts/{id}", otherId).session(userSession))
        .andExpect(status().isForbidden());

    mockMvc
        .perform(get("/api/admin/users/{id}", otherId).session(userSession))
        .andExpect(status().isForbidden());
  }

  @Test
  void userCannotManageOrViewAiAccounts() throws Exception {
    MockHttpSession userSession = login(USER_EMAIL, FixtureUsers.USER_PASSWORD);

    mockMvc
        .perform(get("/api/admin/ai-accounts").session(userSession))
        .andExpect(status().isForbidden());
    mockMvc
        .perform(
            post("/api/admin/ai-accounts")
                .session(userSession)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(validAiAccountBody("user-created", "sk-test-user-1234567890")))
        .andExpect(status().isForbidden());
  }

  @Test
  void anonymousCannotViewAiAccounts() throws Exception {
    mockMvc.perform(get("/api/admin/ai-accounts")).andExpect(status().isUnauthorized());
  }

  @Test
  void adminCanManageAiAccountsAndKeysAreEncryptedAndMasked() throws Exception {
    MockHttpSession adminSession = login(ADMIN_EMAIL, FixtureUsers.ADMIN_PASSWORD);
    String plainKey = "sk-live-super-secret-9876543210";

    MvcResult createResult =
        mockMvc
            .perform(
                post("/api/admin/ai-accounts")
                    .session(adminSession)
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(validAiAccountBody("OpenAI prod", plainKey)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("OpenAI prod"))
            .andExpect(jsonPath("$.provider").value("OPENAI"))
            .andExpect(jsonPath("$.active").value(true))
            .andExpect(jsonPath("$.apiKeyMask").value("sk-••••••••3210"))
            .andExpect(jsonPath("$.apiKey").doesNotExist())
            .andExpect(jsonPath("$.encryptedApiKey").doesNotExist())
            .andReturn();

    String createBody = createResult.getResponse().getContentAsString();
    assertThat(createBody).doesNotContain(plainKey);
    long id = objectMapper.readTree(createBody).get("id").asLong();

    String storedEncrypted =
        jdbcTemplate.queryForObject(
            "select encrypted_api_key from ai_accounts where id = ?", String.class, id);
    assertThat(storedEncrypted).isNotNull().startsWith("enc:v1:").doesNotContain(plainKey);

    MvcResult listResult =
        mockMvc
            .perform(get("/api/admin/ai-accounts").session(adminSession).param("range", "[0,9]"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].apiKeyMask").value("sk-••••••••3210"))
            .andExpect(jsonPath("$[0].apiKey").doesNotExist())
            .andReturn();
    assertThat(listResult.getResponse().getContentAsString()).doesNotContain(plainKey);

    mockMvc
        .perform(get("/api/admin/ai-accounts/{id}", id).session(adminSession))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.apiKeyMask").value("sk-••••••••3210"));

    String updatedKey = "sk-live-updated-key-0000111122";
    MvcResult updateResult =
        mockMvc
            .perform(
                put("/api/admin/ai-accounts/{id}", id)
                    .session(adminSession)
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"name\":\"OpenAI prod\",\"provider\":\"OPENAI\",\"apiKey\":\""
                            + updatedKey
                            + "\",\"active\":false}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.apiKeyMask").value("sk-••••••••1122"))
            .andExpect(jsonPath("$.active").value(false))
            .andReturn();
    assertThat(updateResult.getResponse().getContentAsString())
        .doesNotContain(updatedKey)
        .doesNotContain(plainKey);

    String updatedEncrypted =
        jdbcTemplate.queryForObject(
            "select encrypted_api_key from ai_accounts where id = ?", String.class, id);
    assertThat(updatedEncrypted).isNotEqualTo(storedEncrypted).doesNotContain(updatedKey);

    mockMvc
        .perform(delete("/api/admin/ai-accounts/{id}", id).session(adminSession).with(csrf()))
        .andExpect(status().isOk());
    mockMvc
        .perform(get("/api/admin/ai-accounts/{id}", id).session(adminSession))
        .andExpect(status().isNotFound());
  }

  @Test
  void userCannotReadOtherUsersOwnAccountEvenWithSession() throws Exception {
    MockHttpSession anna = login(USER_EMAIL, FixtureUsers.USER_PASSWORD);
    MockHttpSession piotr = login(OTHER_USER_EMAIL, FixtureUsers.USER_PASSWORD);
    long annaId = findUserIdByEmailAsAdmin(USER_EMAIL);
    long piotrId = findUserIdByEmailAsAdmin(OTHER_USER_EMAIL);

    mockMvc
        .perform(get("/api/accounts/{id}", piotrId).session(anna))
        .andExpect(status().isForbidden());
    mockMvc
        .perform(get("/api/accounts/{id}", annaId).session(piotr))
        .andExpect(status().isForbidden());
    mockMvc
        .perform(get("/api/accounts/me").session(anna))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(annaId));
    mockMvc
        .perform(get("/api/accounts/me").session(piotr))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(piotrId));
  }

  @Test
  void aiAccountValidationDuplicatesAndFiltering() throws Exception {
    MockHttpSession adminSession = login(ADMIN_EMAIL, FixtureUsers.ADMIN_PASSWORD);
    String key = "sk-ant-secret-key-abcdef123456";
    String name = "Anthropic test";

    mockMvc
        .perform(
            post("/api/admin/ai-accounts")
                .session(adminSession)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"name\":\"\",\"provider\":\"ANTHROPIC\",\"apiKey\":\"\",\"active\":true}"))
        .andExpect(status().isBadRequest());

    MvcResult created =
        mockMvc
            .perform(
                post("/api/admin/ai-accounts")
                    .session(adminSession)
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"name\":\""
                            + name
                            + "\",\"provider\":\"ANTHROPIC\",\"apiKey\":\""
                            + key
                            + "\",\"active\":true}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.apiKeyMask").value("sk-••••••••3456"))
            .andReturn();
    long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

    mockMvc
        .perform(
            post("/api/admin/ai-accounts")
                .session(adminSession)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"name\":\"anthropic test\",\"provider\":\"ANTHROPIC\",\"apiKey\":\""
                        + key
                        + "\",\"active\":true}"))
        .andExpect(status().isConflict());

    mockMvc
        .perform(
            get("/api/admin/ai-accounts")
                .session(adminSession)
                .param("filter", "{\"provider\":\"ANTHROPIC\",\"active\":true}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value(id))
        .andExpect(jsonPath("$[0].apiKeyMask").value("sk-••••••••3456"));

    mockMvc
        .perform(
            put("/api/admin/ai-accounts/{id}", id)
                .session(adminSession)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"active\":false}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.apiKeyMask").value("sk-••••••••3456"))
        .andExpect(jsonPath("$.active").value(false));

    mockMvc
        .perform(
            get("/api/admin/ai-accounts")
                .session(adminSession)
                .param("filter", "{\"provider\":\"ANTHROPIC\",\"active\":true}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0]").doesNotExist());

    mockMvc
        .perform(delete("/api/admin/ai-accounts/{id}", id).session(adminSession).with(csrf()))
        .andExpect(status().isOk());
    mockMvc
        .perform(get("/api/admin/ai-accounts/999999").session(adminSession))
        .andExpect(status().isNotFound());
  }

  @Test
  void aiKeyMaskNeverLeaksToRegularUserViews() throws Exception {
    MockHttpSession adminSession = login(ADMIN_EMAIL, FixtureUsers.ADMIN_PASSWORD);
    MockHttpSession userSession = login(USER_EMAIL, FixtureUsers.USER_PASSWORD);
    String key = "sk-ant-secret-key-abcdef123456";

    MvcResult created =
        mockMvc
            .perform(
                post("/api/admin/ai-accounts")
                    .session(adminSession)
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"name\":\"Visible to admin only\",\"provider\":\"ANTHROPIC\",\"apiKey\":\""
                            + key
                            + "\",\"active\":true}"))
            .andExpect(status().isCreated())
            .andReturn();
    long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

    String userSessionJson =
        mockMvc
            .perform(get("/api/auth/session").session(userSession))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
    String userPanel =
        mockMvc
            .perform(get("/panel").session(userSession))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();
    String ownAccount =
        mockMvc
            .perform(get("/api/accounts/me").session(userSession))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

    assertThat(userSessionJson).doesNotContain(key).doesNotContain("sk-••••••••3456");
    assertThat(userPanel).doesNotContain(key).doesNotContain("Visible to admin only");
    assertThat(ownAccount).doesNotContain(key);
    mockMvc
        .perform(get("/api/admin/ai-accounts/{id}", id).session(userSession))
        .andExpect(status().isForbidden());

    mockMvc
        .perform(delete("/api/admin/ai-accounts/{id}", id).session(adminSession).with(csrf()))
        .andExpect(status().isOk());
  }

  private MockHttpSession login(String email, String password) throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                post("/api/auth/login")
                    .with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
            .andExpect(status().isOk())
            .andReturn();
    return (MockHttpSession) result.getRequest().getSession(false);
  }

  private long findUserIdByEmailAsAdmin(String email) throws Exception {
    MockHttpSession adminSession = login(ADMIN_EMAIL, FixtureUsers.ADMIN_PASSWORD);
    MvcResult result =
        mockMvc
            .perform(
                get("/api/admin/users")
                    .session(adminSession)
                    .param("filter", "{\"q\":\"" + email + "\"}"))
            .andExpect(status().isOk())
            .andReturn();
    JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
    assertThat(body).isNotEmpty();
    return body.get(0).get("id").asLong();
  }

  private static String validAiAccountBody(String name, String apiKey) {
    return "{\"name\":\""
        + name
        + "\",\"provider\":\"OPENAI\",\"apiKey\":\""
        + apiKey
        + "\",\"active\":true}";
  }
}
