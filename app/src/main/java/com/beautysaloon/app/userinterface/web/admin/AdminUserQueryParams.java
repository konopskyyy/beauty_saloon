package com.beautysaloon.app.userinterface.web.admin;

import com.beautysaloon.app.domain.user.Role;
import com.beautysaloon.app.domain.user.UserQuery;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;

/** Parses react-admin simple-rest query parameters into typed domain query objects. */
public record AdminUserQueryParams(
    UserQuery.Filter filter, UserQuery.Sort sort, UserQuery.Range range) {

  private static final int DEFAULT_PAGE_SIZE = 10;
  private static final int MAX_PAGE_SIZE = 100;
  private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() {};
  private static final TypeReference<List<Integer>> INT_LIST = new TypeReference<>() {};
  private static final TypeReference<FilterPayload> FILTER_PAYLOAD = new TypeReference<>() {};

  public static AdminUserQueryParams parse(
      String filterJson, String sortJson, String rangeJson, ObjectMapper objectMapper) {
    return new AdminUserQueryParams(
        parseFilter(filterJson, objectMapper),
        parseSort(sortJson, objectMapper),
        parseRange(rangeJson, objectMapper));
  }

  private static UserQuery.Filter parseFilter(String json, ObjectMapper objectMapper) {
    if (isBlank(json)) {
      return UserQuery.Filter.none();
    }
    try {
      FilterPayload payload = objectMapper.readValue(json, FILTER_PAYLOAD);
      return new UserQuery.Filter(payload.q(), payload.role(), payload.active(), payload.id());
    } catch (Exception exception) {
      throw new IllegalArgumentException("Invalid filter parameter", exception);
    }
  }

  private static UserQuery.Sort parseSort(String json, ObjectMapper objectMapper) {
    if (isBlank(json)) {
      return UserQuery.Sort.byId();
    }
    try {
      List<String> sort = objectMapper.readValue(json, STRING_LIST);
      if (sort.size() >= 2) {
        UserQuery.Sort.Direction direction =
            "DESC".equalsIgnoreCase(sort.get(1))
                ? UserQuery.Sort.Direction.DESC
                : UserQuery.Sort.Direction.ASC;
        return new UserQuery.Sort(sort.get(0), direction);
      }
      return UserQuery.Sort.byId();
    } catch (Exception exception) {
      throw new IllegalArgumentException("Invalid sort parameter", exception);
    }
  }

  private static UserQuery.Range parseRange(String json, ObjectMapper objectMapper) {
    if (isBlank(json)) {
      return UserQuery.Range.first(DEFAULT_PAGE_SIZE);
    }
    try {
      List<Integer> range = objectMapper.readValue(json, INT_LIST);
      if (range.size() != 2 || range.get(0) < 0 || range.get(1) < range.get(0)) {
        return UserQuery.Range.first(DEFAULT_PAGE_SIZE);
      }
      int limit = Math.min(range.get(1) - range.get(0) + 1, MAX_PAGE_SIZE);
      return new UserQuery.Range(range.get(0), limit);
    } catch (Exception exception) {
      throw new IllegalArgumentException("Invalid range parameter", exception);
    }
  }

  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }

  private record FilterPayload(String q, Role role, Boolean active, List<Long> id) {}
}
