package me.daejeong.andromeda.common.fixture;

import me.daejeong.andromeda.common.support.PageRequest;

/** PageRequest 테스트 픽스처 */
public class PageRequestFixture {

  /** 기본 페이지 요청 (첫 페이지, 20개) */
  public static PageRequest defaultPage() {
    return PageRequest.defaultPage();
  }

  /** 첫 페이지 요청 (limit 지정) */
  public static PageRequest firstPage(int limit) {
    return PageRequest.of(null, limit, null);
  }

  /** 커서 기반 다음 페이지 요청 */
  public static PageRequest nextPage(String cursor) {
    return PageRequest.withCursor(cursor);
  }

  /** 커서 기반 다음 페이지 요청 (limit 지정) */
  public static PageRequest nextPage(String cursor, int limit) {
    return PageRequest.of(cursor, limit, null);
  }

  /** 정렬 포함 페이지 요청 */
  public static PageRequest sortedPage(String sort) {
    return PageRequest.of(null, 20, sort);
  }

  /** 10개 단위 페이지 요청 */
  public static PageRequest page10() {
    return firstPage(10);
  }

  /** 50개 단위 페이지 요청 */
  public static PageRequest page50() {
    return firstPage(50);
  }
}
