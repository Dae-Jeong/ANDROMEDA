package me.daejeong.andromeda.api.support;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * 커서 기반 페이지네이션 요청
 *
 * <p>무한 스크롤 UI를 위한 커서 기반 페이지네이션입니다.
 *
 * @param cursor 이전 응답의 nextCursor 값 (첫 페이지는 null)
 * @param limit 한 페이지당 조회할 개수 (기본값: 20, 최대: 100)
 * @param sort 정렬 기준 (예: "createdAt,desc")
 */
public record CursorPageRequest(
    String cursor,
    @Min(value = 1, message = "limit은 최소 1이어야 합니다")
        @Max(value = 100, message = "limit은 최대 100까지 가능합니다")
        Integer limit,
    String sort) {

  /** 기본값 적용 */
  public CursorPageRequest {
    if (limit == null) {
      limit = 20;
    }
  }

  /** 기본 페이지 요청 생성 */
  public static CursorPageRequest defaultPage() {
    return new CursorPageRequest(null, 20, null);
  }

  /** 다음 페이지 요청 생성 */
  public static CursorPageRequest withCursor(String cursor) {
    return new CursorPageRequest(cursor, 20, null);
  }
}
