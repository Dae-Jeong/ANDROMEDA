package me.daejeong.andromeda.common.support;

/**
 * 커서 기반 페이지네이션 요청 (Service Layer)
 *
 * @param cursor 이전 응답의 nextCursor 값 (첫 페이지는 null)
 * @param limit 한 페이지당 조회할 개수
 * @param sort 정렬 기준 (예: "createdAt,desc")
 */
public record PageRequest(String cursor, int limit, String sort) {

  private static final int DEFAULT_LIMIT = 20;
  private static final int MAX_LIMIT = 100;

  public PageRequest {
    if (limit <= 0) {
      limit = DEFAULT_LIMIT;
    }
    if (limit > MAX_LIMIT) {
      limit = MAX_LIMIT;
    }
  }

  public static PageRequest of(String cursor, Integer limit, String sort) {
    return new PageRequest(cursor, limit != null ? limit : DEFAULT_LIMIT, sort);
  }

  public static PageRequest defaultPage() {
    return new PageRequest(null, DEFAULT_LIMIT, null);
  }

  public static PageRequest withCursor(String cursor) {
    return new PageRequest(cursor, DEFAULT_LIMIT, null);
  }
}
