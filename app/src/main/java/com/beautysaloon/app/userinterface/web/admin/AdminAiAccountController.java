package com.beautysaloon.app.userinterface.web.admin;

import com.beautysaloon.app.application.ai.AdminAiAccountQuery;
import com.beautysaloon.app.application.ai.AiAccountService;
import com.beautysaloon.app.domain.ai.AiAccount;
import com.beautysaloon.app.domain.ai.AiAccountQuery;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/api/admin/ai-accounts")
public class AdminAiAccountController {

  private static final String CONTENT_RANGE_UNIT = "ai-accounts";

  private final AdminAiAccountQuery aiAccountQuery;
  private final AiAccountService aiAccountService;
  private final ObjectMapper objectMapper;

  public AdminAiAccountController(
      AdminAiAccountQuery aiAccountQuery,
      AiAccountService aiAccountService,
      ObjectMapper objectMapper) {
    this.aiAccountQuery = aiAccountQuery;
    this.aiAccountService = aiAccountService;
    this.objectMapper = objectMapper;
  }

  @GetMapping
  public ResponseEntity<List<AiAccountResponse>> list(
      @RequestParam(required = false) String filter,
      @RequestParam(required = false) String sort,
      @RequestParam(required = false) String range) {
    AdminAiAccountQueryParams params =
        AdminAiAccountQueryParams.parse(filter, sort, range, objectMapper);
    AiAccountQuery.Page page = aiAccountQuery.list(params.filter(), params.sort(), params.range());
    List<AiAccountResponse> data = page.content().stream().map(AiAccountResponse::from).toList();
    int from = page.offset();
    int last = page.total() == 0 ? from : from + data.size() - 1;
    return ResponseEntity.ok()
        .header(
            HttpHeaders.CONTENT_RANGE,
            CONTENT_RANGE_UNIT + " " + from + "-" + last + "/" + page.total())
        .body(data);
  }

  @GetMapping("/{id}")
  public AiAccountResponse getOne(@PathVariable Long id) {
    return AiAccountResponse.from(aiAccountService.getById(id));
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public AiAccountResponse create(@Valid @RequestBody CreateAiAccountRequest request) {
    return AiAccountResponse.from(aiAccountService.create(request.toCommand()));
  }

  @PutMapping("/{id}")
  public AiAccountResponse update(
      @PathVariable Long id, @Valid @RequestBody UpdateAiAccountRequest request) {
    AiAccount updated = aiAccountService.update(id, request.toCommand());
    return AiAccountResponse.from(updated);
  }

  @DeleteMapping("/{id}")
  public AiAccountResponse delete(@PathVariable Long id) {
    AiAccount deleted = aiAccountService.delete(id);
    return AiAccountResponse.from(deleted);
  }
}
