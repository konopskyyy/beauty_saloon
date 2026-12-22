package com.beautysaloon.app.domain.ai;

import java.util.List;

/** Typed read specification for AI account listings. */
public final class AiAccountQuery {

  private AiAccountQuery() {}

  public record Filter(String search, AiProvider provider, Boolean active) {
    public static Filter none() {
      return new Filter(null, null, null);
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

  public record Page(List<AiAccount> content, long total, int offset) {}
}
