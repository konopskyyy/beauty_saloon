package com.beautysaloon.app.userinterface.web.admin;

import com.beautysaloon.app.domain.ai.AiAccountQuery;
import com.beautysaloon.app.domain.ai.AiProvider;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;

/** Parses react-admin simple-rest query parameters for AI accounts. */
public record AdminAiAccountQueryParams(
    AiAccountQuery.Filter filter, AiAccountQuery.Sort sort, AiAccountQuery.Range range) {

  private static final int DEFAULT_PAGE_SIZE = 10;
  private static final int MAX_PAGE_SIZE = 100;
  private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() {};
  private static final TypeReference<List<Integer>> INT_LIST = new TypeReference<>() {};
  private static final TypeReference<FilterPayload> FILTER_PAYLOAD = new TypeReference<>() {};

  public static AdminAiAccountQueryParams parse(
      String filterJson, String sortJson, String rangeJson, ObjectMapper objectMapper) {
    return new AdminAiAccountQueryParams(
        parseFilter(filterJson, objectMapper),
        parseSort(sortJson, objectMapper),
        parseRange(rangeJson, objectMapper));
  }

  private static AiAccountQuery.Filter parseFilter(String json, ObjectMapper objectMapper) {
    if (isBlank(json)) {
      return AiAccountQuery.Filter.none();
    }
    try {
      FilterPayload payload = objectMapper.readValue(json, FILTER_PAYLOAD);
      return new AiAccountQuery.Filter(payload.q(), payload.provider(), payload.active());
    } catch (Exception exception) {
      throw new IllegalArgumentException("Invalid filter parameter", exception);
    }
  }

  private static AiAccountQuery.Sort parseSort(String json, ObjectMapper objectMapper) {
    if (isBlank(json)) {
      return AiAccountQuery.Sort.byId();
    }
    try {
      List<String> sort = objectMapper.readValue(json, STRING_LIST);
      if (sort.size() >= 2) {
        AiAccountQuery.Sort.Direction direction =
            "DESC".equalsIgnoreCase(sort.get(1))
                ? AiAccountQuery.Sort.Direction.DESC
                : AiAccountQuery.Sort.Direction.ASC;
        return new AiAccountQuery.Sort(sort.get(0), direction);
      }
      return AiAccountQuery.Sort.byId();
    } catch (Exception exception) {
      throw new IllegalArgumentException("Invalid sort parameter", exception);
    }
  }

  private static AiAccountQuery.Range parseRange(String json, ObjectMapper objectMapper) {
    if (isBlank(json)) {
      return AiAccountQuery.Range.first(DEFAULT_PAGE_SIZE);
    }
    try {
      List<Integer> range = objectMapper.readValue(json, INT_LIST);
      if (range.size() != 2 || range.get(0) < 0 || range.get(1) < range.get(0)) {
        return AiAccountQuery.Range.first(DEFAULT_PAGE_SIZE);
      }
      int limit = Math.min(range.get(1) - range.get(0) + 1, MAX_PAGE_SIZE);
      return new AiAccountQuery.Range(range.get(0), limit);
    } catch (Exception exception) {
      throw new IllegalArgumentException("Invalid range parameter", exception);
    }
  }

  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }

  private record FilterPayload(String q, AiProvider provider, Boolean active) {}
}
