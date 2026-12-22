package com.beautysaloon.app.domain.user;

import java.util.List;

/** Typed read specification shared by the application layer and the persistence adapter. */
public final class UserQuery {

  private UserQuery() {}

  public record Filter(String search, Role role, Boolean active, List<Long> ids) {
    public static Filter none() {
      return new Filter(null, null, null, null);
    }

    public boolean isEmpty() {
      return (search == null || search.isBlank())
          && role == null
          && active == null
          && (ids == null || ids.isEmpty());
    }
  }

  public record Sort(String field, Direction direction) {
    public enum Direction {
      ASC,
      DESC
    }

    public static Sort byId() {
      return new Sort("id", Direction.ASC);
    }
  }

  public record Range(int offset, int limit) {
    public static Range first(int size) {
      return new Range(0, size);
    }
  }

  public record Page(List<User> content, long total, int offset) {}
}
