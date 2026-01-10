package me.daejeong.andromeda.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * API 성공 응답 래퍼.
 *
 * <p>모든 API 성공 응답은 이 형식을 따릅니다:
 *
 * <pre>{@code
 * {
 *   "success": true,
 *   "data": { ... },
 *   "pagination": { ... }  // 목록 조회 시에만
 * }
 * }</pre>
 *
 * @param <T> 응답 데이터 타입
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(boolean success, T data, Pagination pagination) {

  /** 단건 조회/생성/수정 응답 */
  public static <T> ApiResponse<T> of(T data) {
    return new ApiResponse<>(true, data, null);
  }

  /** 목록 조회 응답 (페이지네이션 포함) */
  public static <T> ApiResponse<T> of(T data, Pagination pagination) {
    return new ApiResponse<>(true, data, pagination);
  }

  /** 데이터 없는 성공 응답 (DELETE 등) */
  public static ApiResponse<Void> ok() {
    return new ApiResponse<>(true, null, null);
  }

  /**
   * Cursor 기반 페이지네이션 정보.
   *
   * @param nextCursor 다음 페이지 커서 (마지막 페이지면 null)
   * @param hasMore 다음 페이지 존재 여부
   * @param limit 페이지당 항목 수
   */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public record Pagination(String nextCursor, boolean hasMore, int limit) {

    public static Pagination of(String nextCursor, boolean hasMore, int limit) {
      return new Pagination(nextCursor, hasMore, limit);
    }
  }
}
